public class Main {
    public static void main(String[] args) {
        HashMap<String, Integer> map = new HashMap<>();
        map.put("apple", 5);
        map.put("banana", 3);
        System.out.println("apple = " + map.get("apple")); // apple = 5
        System.out.println("banana exists? " + map.containsKey("banana")); // true

        map.put("apple", 7); // update
        System.out.println("apple updated = " + map.get("apple")); // 7

        map.remove("banana");
        System.out.println("banana exists? " + map.containsKey("banana")); // false

        for (HashMap.Entry<String, Integer> entry : map) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }
}
