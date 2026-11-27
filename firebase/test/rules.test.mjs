// Security rules tests. Run inside the Realtime Database emulator:
//   npx firebase-tools@13 emulators:exec --only database --project demo-guardian "npm test"
import { readFileSync } from 'node:fs';
import { after, before, beforeEach, describe, it } from 'node:test';
import {
  assertFails,
  assertSucceeds,
  initializeTestEnvironment,
} from '@firebase/rules-unit-testing';
import firebase from 'firebase/compat/app';
import 'firebase/compat/database';

const TS = firebase.database.ServerValue.TIMESTAMP;
const HOUR = 60 * 60 * 1000;
const CODE = 'ABCD2345';

let env;

before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-guardian',
    database: {
      rules: readFileSync(new URL('../database.rules.json', import.meta.url), 'utf8'),
    },
  });
});

after(async () => {
  await env?.cleanup();
});

beforeEach(async () => {
  await env.clearDatabase();
});

const db = (uid) => env.authenticatedContext(uid).database();
const anon = () => env.unauthenticatedContext().database();

async function seed(values) {
  await env.withSecurityRulesDisabled(async (ctx) => {
    await ctx.database().ref().update(values);
  });
}

async function seedFamily() {
  await seed({
    'users/guardian': { displayName: 'Abba', createdAt: 1, familyId: 'fam1' },
    'families/fam1': { name: 'Sobuj', ownerUid: 'guardian', createdAt: 1 },
    'familyMembers/fam1/guardian': { role: 'guardian', displayName: 'Abba', joinedAt: 1 },
    'users/child': { displayName: 'Rafi', createdAt: 1 },
    'users/child2': { displayName: 'Mim', createdAt: 1 },
    'users/stranger': { displayName: 'X', createdAt: 1 },
  });
}

async function seedInvite(overrides = {}, code = CODE) {
  await seed({
    [`invites/${code}`]: {
      familyId: 'fam1',
      familyName: 'Sobuj',
      role: 'member',
      createdBy: 'guardian',
      createdByName: 'Abba',
      createdAt: 1,
      expiresAt: Date.now() + HOUR,
      ...overrides,
    },
  });
}

function joinUpdate(uid, member = {}, code = CODE) {
  return {
    [`invites/${code}/usedBy`]: uid,
    [`invites/${code}/usedAt`]: TS,
    [`familyMembers/fam1/${uid}`]: {
      role: 'member',
      displayName: 'Rafi',
      joinedAt: TS,
      inviteCode: code,
      consentVersion: 1,
      consentAcceptedAt: TS,
      ...member,
    },
    [`users/${uid}/familyId`]: 'fam1',
  };
}

async function seedJoinedChild() {
  await seedFamily();
  await seedInvite({ usedBy: 'child', usedAt: 2 });
  await seed({
    'familyMembers/fam1/child': {
      role: 'member', displayName: 'Rafi', joinedAt: 2,
      inviteCode: CODE, consentVersion: 1, consentAcceptedAt: 2,
    },
    'users/child/familyId': 'fam1',
  });
}

describe('users', () => {
  it('denies unauthenticated reads', async () => {
    await seedFamily();
    await assertFails(anon().ref('users/guardian').once('value'));
  });

  it('lets a user write and read only their own profile', async () => {
    await assertSucceeds(db('alice').ref('users/alice').set({ displayName: 'Alice', createdAt: TS }));
    await assertSucceeds(db('alice').ref('users/alice').once('value'));
    await assertFails(db('bob').ref('users/alice').once('value'));
    await assertFails(db('bob').ref('users/alice').set({ displayName: 'Hacked', createdAt: TS }));
  });

  it('rejects a familyId for a family the user is not in', async () => {
    await seedFamily();
    await assertFails(db('stranger').ref('users/stranger/familyId').set('fam1'));
  });
});

describe('family creation', () => {
  it('allows creating a family with yourself as guardian', async () => {
    await db('alice').ref('users/alice').set({ displayName: 'Alice', createdAt: TS });
    await assertSucceeds(db('alice').ref().update({
      'families/famA': { name: 'Alice family', ownerUid: 'alice', createdAt: TS },
      'familyMembers/famA/alice': { role: 'guardian', displayName: 'Alice', joinedAt: TS },
      'users/alice/familyId': 'famA',
    }));
  });

  it('rejects a family owned by someone else', async () => {
    await assertFails(db('alice').ref().update({
      'families/famA': { name: 'Fake', ownerUid: 'bob', createdAt: TS },
      'familyMembers/famA/alice': { role: 'guardian', displayName: 'Alice', joinedAt: TS },
    }));
  });

  it('rejects becoming guardian of an existing family without an invite', async () => {
    await seedFamily();
    await assertFails(db('stranger').ref('familyMembers/fam1/stranger').set({
      role: 'guardian', displayName: 'X', joinedAt: TS,
    }));
  });

  it('hides a family from non-members', async () => {
    await seedFamily();
    await assertFails(db('stranger').ref('families/fam1').once('value'));
    await assertFails(db('stranger').ref('familyMembers/fam1').once('value'));
    await assertSucceeds(db('guardian').ref('families/fam1').once('value'));
  });
});

describe('invites', () => {
  const invite = (overrides = {}) => ({
    familyId: 'fam1', familyName: 'Sobuj', role: 'member',
    createdBy: 'guardian', createdByName: 'Abba',
    createdAt: TS, expiresAt: Date.now() + 12 * HOUR, ...overrides,
  });

  it('allows the guardian to create an invite', async () => {
    await seedFamily();
    await assertSucceeds(db('guardian').ref(`invites/${CODE}`).set(invite()));
  });

  it('rejects invites from non-guardians', async () => {
    await seedFamily();
    await assertFails(db('stranger').ref(`invites/${CODE}`).set(invite({ createdBy: 'stranger' })));
  });

  it('rejects invites valid for more than 24 hours', async () => {
    await seedFamily();
    await assertFails(db('guardian').ref(`invites/${CODE}`).set(invite({ expiresAt: Date.now() + 25 * HOUR })));
  });

  it('rejects badly formatted codes', async () => {
    await seedFamily();
    await assertFails(db('guardian').ref('invites/abc').set(invite()));
    await assertFails(db('guardian').ref('invites/ABCD234O').set(invite()));
  });

  it('lets any signed-in user read an invite by its code, but not list invites', async () => {
    await seedFamily();
    await seedInvite();
    await assertSucceeds(db('child').ref(`invites/${CODE}`).once('value'));
    await assertFails(db('child').ref('invites').once('value'));
    await assertFails(anon().ref(`invites/${CODE}`).once('value'));
  });
});

describe('joining a family', () => {
  it('allows joining with a valid invite and consent', async () => {
    await seedFamily();
    await seedInvite();
    await assertSucceeds(db('child').ref().update(joinUpdate('child')));
    await assertSucceeds(db('child').ref('families/fam1').once('value'));
  });

  it('rejects joining without recorded consent', async () => {
    await seedFamily();
    await seedInvite();
    const update = joinUpdate('child');
    delete update['familyMembers/fam1/child'].consentVersion;
    delete update['familyMembers/fam1/child'].consentAcceptedAt;
    await assertFails(db('child').ref().update(update));
  });

  it('rejects an expired invite', async () => {
    await seedFamily();
    await seedInvite({ expiresAt: Date.now() - 1000 });
    await assertFails(db('child').ref().update(joinUpdate('child')));
  });

  it('rejects reusing an invite', async () => {
    await seedFamily();
    await seedInvite();
    await assertSucceeds(db('child').ref().update(joinUpdate('child')));
    await assertFails(db('child2').ref().update(joinUpdate('child2', { displayName: 'Mim' })));
  });

  it('rejects joining with a higher role than the invite grants', async () => {
    await seedFamily();
    await seedInvite();
    await assertFails(db('child').ref().update(joinUpdate('child', { role: 'guardian' })));
  });

  it('rejects joining without marking the invite used', async () => {
    await seedFamily();
    await seedInvite();
    const update = joinUpdate('child');
    delete update[`invites/${CODE}/usedBy`];
    delete update[`invites/${CODE}/usedAt`];
    await assertFails(db('child').ref().update(update));
  });
});

describe('membership changes', () => {
  it('prevents a member from changing their own role', async () => {
    await seedJoinedChild();
    await assertFails(db('child').ref('familyMembers/fam1/child/role').set('guardian'));
  });

  it('lets the guardian remove a member', async () => {
    await seedJoinedChild();
    await assertSucceeds(db('guardian').ref('familyMembers/fam1/child').remove());
    await assertFails(db('child').ref('families/fam1').once('value'));
  });

  it('prevents a member from removing the guardian', async () => {
    await seedJoinedChild();
    await assertFails(db('child').ref('familyMembers/fam1/guardian').remove());
  });

  it('lets a member leave, but not the guardian', async () => {
    await seedJoinedChild();
    await assertSucceeds(db('child').ref().update({
      'familyMembers/fam1/child': null,
      'users/child/familyId': null,
    }));
    await assertFails(db('guardian').ref('familyMembers/fam1/guardian').remove());
  });
});
