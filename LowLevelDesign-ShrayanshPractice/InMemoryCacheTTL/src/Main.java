package src;
//Lazy Expiration
//public class Main {
//    public static void main(String[] args) throws InterruptedException {
//        Clock clock = new SystemClock();
//        EvictionPolicy evictionPolicy = new TTLBasedEviction();
//        InMemoryKeyValueStore store = new InMemoryKeyValueStore(evictionPolicy, clock);
//
//        testBasicSetGetExpire(store);
//        testNoTTL(store);
//        testDelete(store);
//        testExists(store);
//        testUpdateTTL(store);
//        testInvalidInputs(store);
//        testClearAndSize(store);
//
//        System.out.println("\n==== ALL TESTS COMPLETE ====");
//    }
//
//    static void testBasicSetGetExpire(InMemoryKeyValueStore store) throws InterruptedException {
//        System.out.println("\n==== TEST: BASIC SET/GET/EXPIRE ====");
//        store.clear();
//        store.set("a", "apple", 1000L);
//        System.out.println("Get 'a' immediately: " + store.get("a")); // Expect "apple"
//        Thread.sleep(1100);
//        store.clearExpiredEntries();
//        System.out.println("Get 'a' after TTL: " + store.get("a")); // Expect null
//    }
//
//    static void testNoTTL(InMemoryKeyValueStore store) throws InterruptedException {
//        System.out.println("\n==== TEST: NO TTL (PERMANENT KEY) ====");
//        store.clear();
//        store.set("b", "banana", null);
//        System.out.println("Get 'b': " + store.get("b")); // Expect "banana"
//        Thread.sleep(500);
//        store.clearExpiredEntries();
//        System.out.println("Get 'b' after 500ms: " + store.get("b")); // Still "banana"
//    }
//
//    static void testDelete(InMemoryKeyValueStore store) {
//        System.out.println("\n==== TEST: DELETE KEY ====");
//        store.clear();
//        store.set("c", "carrot", null);
//        System.out.println("Get 'c' before delete: " + store.get("c")); // "carrot"
//        store.delete("c");
//        System.out.println("Get 'c' after delete: " + store.get("c")); // null
//    }
//
//    static void testExists(InMemoryKeyValueStore store) throws InterruptedException {
//        System.out.println("\n==== TEST: EXISTS METHOD ====");
//        store.clear();
//        store.set("d", "dog", 500L);
//        System.out.println("Exists 'd': " + store.exists("d")); // true
//        Thread.sleep(600);
//        store.clearExpiredEntries();
//        System.out.println("Exists 'd' after expiry: " + store.exists("d")); // false
//    }
//
//    static void testUpdateTTL(InMemoryKeyValueStore store) throws InterruptedException {
//        System.out.println("\n==== TEST: UPDATE TTL ====");
//        store.clear();
//        store.set("e", "egg", 500L);
//        System.out.println("Get 'e': " + store.get("e")); // "egg"
//        Thread.sleep(400);
//        store.updateTTL("e", 1000L); // Extend TTL
//        System.out.println("Get 'e' after TTL update: " + store.get("e")); // "egg"
//        Thread.sleep(600);
//        store.clearExpiredEntries();
//        System.out.println("Get 'e' after extension (should still exist): " + store.get("e")); // "egg"
//        Thread.sleep(500);
//        store.clearExpiredEntries();
//        System.out.println("Get 'e' after full expiry: " + store.get("e")); // null
//    }
//
//    static void testInvalidInputs(InMemoryKeyValueStore store) {
//        System.out.println("\n==== TEST: INVALID INPUTS ====");
//        store.clear();
//        try {
//            store.set(null, "null", 100L);
//        } catch (InvalidKeyException ex) {
//            System.out.println("Caught expected InvalidKeyException for null key: " + ex.getMessage());
//        }
//        try {
//            store.set("f", "fish", -5L);
//        } catch (InvalidTTLException ex) {
//            System.out.println("Caught expected InvalidTTLException: " + ex.getMessage());
//        }
//        try {
//            store.delete("");
//        } catch (InvalidKeyException ex) {
//            System.out.println("Caught expected InvalidKeyException for empty key: " + ex.getMessage());
//        }
//    }
//
//    static void testClearAndSize(InMemoryKeyValueStore store) {
//        System.out.println("\n==== TEST: CLEAR AND SIZE ====");
//        store.clear();
//        store.set("x", "xylophone", null);
//        store.set("y", "yak", null);
//        System.out.println("Size before clear: " + store.size()); // Expect 2
//        store.clear();
//        System.out.println("Size after clear: " + store.size()); // Expect 0
//    }
//}

//Background expiration.

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Clock clock = new SystemClock();
        EvictionPolicy evictionPolicy = new TTLBasedEviction();
        InMemoryKeyValueStore store = new InMemoryKeyValueStore(evictionPolicy, clock);

        // Start background expiration: 1s interval
        TTLManager ttlManager = new TTLManager(store, clock);
        Thread ttlThread = new Thread(ttlManager);
        ttlThread.setDaemon(true);
        ttlThread.start();

        testSetGetTTL(store);
        testNoTTL(store);
        testDelete(store);
        testExists(store);
        testUpdateTTL(store);
        testInvalidInput(store);
        testClearAndSize(store);
        testMultipleKeysAndOverwrite(store);
        testPermanentKeyUnaffected(store);
        testTTLEdgeCases(store);

        // Clean shutdown
        ttlManager.stop();
        ttlThread.interrupt();

        System.out.println("\n==== ALL TESTS COMPLETE ====");
    }

    static void testSetGetTTL(InMemoryKeyValueStore store) throws InterruptedException {
        System.out.println("\n==== TEST: Set/Get/Expire TTL ====");
        store.clear();
        store.set("ttl", "timed", 800L);
        System.out.println("Get 'ttl' right away: " + store.get("ttl")); // "timed"
        Thread.sleep(900); // Wait for expiry
        System.out.println("Get 'ttl' after expiry: " + store.get("ttl")); // null
    }

    static void testNoTTL(InMemoryKeyValueStore store) throws InterruptedException {
        System.out.println("\n==== TEST: No TTL (permanent key) ====");
        store.clear();
        store.set("perm", "stay", null);
        System.out.println("Get 'perm': " + store.get("perm")); // "stay"
        Thread.sleep(600);
        System.out.println("Get 'perm' after 600ms: " + store.get("perm")); // "stay"
    }

    static void testDelete(InMemoryKeyValueStore store) {
        System.out.println("\n==== TEST: Delete ====");
        store.clear();
        store.set("delete", "me", null);
        System.out.println("Get 'delete': " + store.get("delete")); // "me"
        store.delete("delete");
        System.out.println("Get 'delete' after delete: " + store.get("delete")); // null
    }

    static void testExists(InMemoryKeyValueStore store) throws InterruptedException {
        System.out.println("\n==== TEST: Exists ====");
        store.clear();
        store.set("exist", "yes", 500L);
        System.out.println("Exists 'exist': " + store.exists("exist")); // true
        Thread.sleep(700);
        System.out.println("Exists 'exist' after expiry: " + store.exists("exist")); // false
    }

    static void testUpdateTTL(InMemoryKeyValueStore store) throws InterruptedException {
        System.out.println("\n==== TEST: Update TTL ====");
        store.clear();
        store.set("egg", "fresh", 500L);
        Thread.sleep(400);
        store.updateTTL("egg", 1000L); // Extend TTL
        System.out.println("Get 'egg' after TTL update: " + store.get("egg")); // "fresh"
        Thread.sleep(700);
        System.out.println("Get 'egg' after 1100ms: " + store.get("egg")); // "fresh"
        Thread.sleep(400);
        System.out.println("Get 'egg' after full expiry: " + store.get("egg")); // null
    }

    static void testInvalidInput(InMemoryKeyValueStore store) {
        System.out.println("\n==== TEST: Invalid Input ====");
        store.clear();
        try {
            store.set(null, "fail", 100L);
        } catch (InvalidKeyException e) {
            System.out.println("Expected: " + e.getMessage());
        }
        try {
            store.set("", "fail", 100L);
        } catch (InvalidKeyException e) {
            System.out.println("Expected: " + e.getMessage());
        }
        try {
            store.set("badttl", "fail", -5L);
        } catch (InvalidTTLException e) {
            System.out.println("Expected: " + e.getMessage());
        }
    }

    static void testClearAndSize(InMemoryKeyValueStore store) {
        System.out.println("\n==== TEST: Clear and Size ====");
        store.clear();
        store.set("x", "1", null);
        store.set("y", "2", null);
        System.out.println("Size before clear: " + store.size()); // 2
        store.clear();
        System.out.println("Size after clear: " + store.size()); // 0
    }

    static void testMultipleKeysAndOverwrite(InMemoryKeyValueStore store) throws InterruptedException {
        System.out.println("\n==== TEST: Multiple Keys & Overwrite ====");
        store.clear();
        store.set("key1", "v1", 900L);
        store.set("key2", "v2", 900L);
        store.set("key1", "v1new", 900L); // Overwrite key1
        System.out.println("Get 'key1': " + store.get("key1")); // v1new
        System.out.println("Get 'key2': " + store.get("key2")); // v2
        Thread.sleep(950);
        System.out.println("Get 'key1' after expiry: " + store.get("key1")); // null
        System.out.println("Get 'key2' after expiry: " + store.get("key2")); // null
    }

    static void testPermanentKeyUnaffected(InMemoryKeyValueStore store) throws InterruptedException {
        System.out.println("\n==== TEST: Permanent Key Unaffected by Expiry of Others ====");
        store.clear();
        store.set("perm", "immortal", null);
        store.set("temp", "gone soon", 600L);
        Thread.sleep(700);
        System.out.println("Get 'temp' after expiry: " + store.get("temp")); // null
        System.out.println("Get 'perm' (should exist): " + store.get("perm")); // immortal
    }

    static void testTTLEdgeCases(InMemoryKeyValueStore store) throws InterruptedException {
        System.out.println("\n==== TEST: TTL Edge Cases ====");
        store.clear();
        store.set("immediate", "gone", 0L); // Expire instantly
        Thread.sleep(50);
        System.out.println("Get 'immediate': " + store.get("immediate")); // null

        store.set("longttl", "long", 10000L); // Long TTL
        System.out.println("Get 'longttl': " + store.get("longttl")); // "long"
    }
}
