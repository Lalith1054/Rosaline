const { describe, it, before, after, beforeEach } = require('node:test');
const fs = require('node:fs');
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');

const PROJECT_ID = 'gen-lang-client-0237524976';
const DATABASE_ID = 'ai-studio-android-rosaline-0a03925b-2e57-4499-ab21-a8d8ac1be2d5';

const [host, portStr] = (process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8085').split(':');
const port = Number(portStr);

let testEnv;

function validProduct(overrides = {}) {
  const now = new Date();
  return {
    name: 'Dove Bodywash',
    startTimeMillis: 1700000000000,
    active: true,
    tag: 'Bodywash',
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validSettings(overrides = {}) {
  const now = new Date();
  return {
    selectedTheme: 'CLASSIC_WHITE',
    darkModeEnabled: false,
    countStartDayAsDayOne: true,
    githubRepo: 'lalith0918/Rosaline',
    customTags: ['Serum', 'Sunscreen'],
    email: 'user@gmail.com',
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

describe('Rosaline Firestore Security Rules', () => {
  before(async () => {
    testEnv = await initializeTestEnvironment({
      projectId: PROJECT_ID,
      firestore: {
        host,
        port,
        rules: fs.readFileSync('firestore.rules', 'utf8'),
      },
    });
  });

  beforeEach(async () => {
    await testEnv.clearFirestore();
  });

  after(async () => {
    await testEnv.cleanup();
  });

  it('denies unauthenticated read and write on products and settings', async () => {
    const anonDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
    await assertFails(anonDb.collection('users').doc('alice').collection('products').doc('p1').get());
    await assertFails(
      anonDb.collection('users').doc('alice').collection('products').doc('p1').set(validProduct())
    );
    await assertFails(anonDb.collection('users').doc('alice').collection('settings').doc('preferences').get());
    await assertFails(
      anonDb.collection('users').doc('alice').collection('settings').doc('preferences').set(validSettings())
    );
  });

  it('denies cross-user read, create, update, and delete', async () => {
    const aliceDb = testEnv.authenticatedContext('alice').firestore(DATABASE_ID);
    const bobDb = testEnv.authenticatedContext('bob').firestore(DATABASE_ID);

    await assertSucceeds(
      aliceDb.collection('users').doc('alice').collection('products').doc('p1').set(validProduct())
    );

    await assertFails(bobDb.collection('users').doc('alice').collection('products').doc('p1').get());
    await assertFails(
      bobDb.collection('users').doc('alice').collection('products').doc('p2').set(validProduct())
    );
    await assertFails(
      bobDb.collection('users').doc('alice').collection('products').doc('p1').update({ name: 'Hijacked' })
    );
    await assertFails(bobDb.collection('users').doc('alice').collection('products').doc('p1').delete());
  });

  it('allows owner to create, read, update (preserving createdAt), and delete products', async () => {
    const aliceDb = testEnv.authenticatedContext('alice').firestore(DATABASE_ID);
    const ref = aliceDb.collection('users').doc('alice').collection('products').doc('prod-1');
    const created = validProduct();

    await assertSucceeds(ref.set(created));
    await assertSucceeds(ref.get());
    await assertSucceeds(
      ref.update({
        active: false,
        endTimeMillis: 1700086400000,
        updatedAt: new Date(),
      })
    );
    await assertSucceeds(ref.delete());
  });

  it('rejects product updates that mutate createdAt or write unknown/invalid fields', async () => {
    const aliceDb = testEnv.authenticatedContext('alice').firestore(DATABASE_ID);
    const ref = aliceDb.collection('users').doc('alice').collection('products').doc('prod-2');

    await assertSucceeds(ref.set(validProduct({ createdAt: new Date(Date.now() - 10_000) })));

    // Mutating createdAt must fail
    await assertFails(ref.update({ createdAt: new Date() }));

    // Unknown field must fail
    await assertFails(
      aliceDb.collection('users').doc('alice').collection('products').doc('prod-bad').set(
        validProduct({ extraField: 'nope' })
      )
    );

    // Empty name must fail
    await assertFails(
      aliceDb.collection('users').doc('alice').collection('products').doc('prod-empty').set(
        validProduct({ name: '' })
      )
    );

    // endTimeMillis before startTimeMillis must fail
    await assertFails(
      aliceDb.collection('users').doc('alice').collection('products').doc('prod-time').set(
        validProduct({ startTimeMillis: 2000, endTimeMillis: 1000 })
      )
    );
  });

  it('allows owner to save and update preferences and blocks invalid theme or doc ID', async () => {
    const aliceDb = testEnv.authenticatedContext('alice').firestore(DATABASE_ID);
    const prefRef = aliceDb.collection('users').doc('alice').collection('settings').doc('preferences');

    await assertSucceeds(prefRef.set(validSettings()));
    await assertSucceeds(prefRef.get());
    await assertSucceeds(
      prefRef.update({
        selectedTheme: 'CHOCOLATE_MILKSHAKE',
        darkModeEnabled: true,
        fontScale: 1.15,
        selectedAppIcon: 'INVERTED',
        updatedAt: new Date(),
      })
    );

    // Wrong settingId must fail
    await assertFails(
      aliceDb.collection('users').doc('alice').collection('settings').doc('other').set(validSettings())
    );

    // Invalid theme enum must fail
    await assertFails(
      prefRef.update({
        selectedTheme: 'INVALID_THEME',
        updatedAt: new Date(),
      })
    );

    // Out-of-range fontScale must fail
    await assertFails(
      prefRef.update({
        fontScale: 2.5,
        updatedAt: new Date(),
      })
    );

    // Invalid selectedAppIcon must fail
    await assertFails(
      prefRef.update({
        selectedAppIcon: 'NEON',
        updatedAt: new Date(),
      })
    );
  });
});
