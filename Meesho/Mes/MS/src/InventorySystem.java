import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

public class InventorySystem {
    ConcurrentHashMap<Product,Integer> inventoryMap;
    ConcurrentHashMap<Product,Integer> reservedMap;
    HashMap<String,Order> orderMap;
    HashMap<String,Product> productMap;
    ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(10);

    public InventorySystem(){
        this.inventoryMap = new ConcurrentHashMap<>();
        this.reservedMap = new ConcurrentHashMap<>();
        orderMap = new HashMap<>();
        productMap = new HashMap<>();
    }


   boolean blockInventory(String productID,int count,String orderID){
        if(!productMap.containsKey(productID))
            return false;
        Product product = productMap.get(productID);
        try{
            product.lock();
            if(inventoryMap.containsKey(product) && inventoryMap.get(product)>=count){
                addProduct(productID,"",-count);
                updateReservedMap(productID,count);
                Order order = new Order(orderID,count,productID);
                Runnable task = () -> release(orderID);
                scheduledExecutorService.schedule(task,2, TimeUnit.SECONDS);
                orderMap.put(orderID,order);
                return true;
            }
            else{
                System.out.println("Requested count is greater than available count");
                return false;
            }
        }
        finally {
            product.unlock();
        }
    }

    void release(String orderID){
        Order order = orderMap.get(orderID);
        //update reserved map and inventory.
        updateInventory(order.getProductId(),order.getQuantity());
        updateReservedMap(order.getProductId(),-order.getQuantity());
        orderMap.remove(orderID);
    }

    boolean confirmOrder(String orderID){
        if(orderMap.containsKey(orderID)){
            System.out.println("Order is confirmed "+orderID);
            orderMap.remove(orderID);
            return true;
        }
        System.out.println("Order is not confirmed "+orderID);
        return false;
    }

    void addProduct(String productId,String name,int quantity){
        if(!productMap.containsKey(productId)){
            Product product = new Product(productId);
            productMap.put(productId,product);
        }
        Product product=productMap.get(productId);
        try{
            product.lock();
            if(!inventoryMap.containsKey(product))
                inventoryMap.put(product,quantity);
            else{
                quantity+=inventoryMap.get(product);
                inventoryMap.put(product,quantity);
            }
            System.out.println("Product added, now quantity is "+ inventoryMap.get(product));
        }
        finally{
            product.unlock();
        }
    }

    Integer getInventory(String productID){
        Integer inv = inventoryMap.get(productMap.get(productID));
        System.out.println("Curent inventory for "+ productID +" : " + inv);
        return inv;
    }

    boolean updateInventory(String productID,int quantity){
        Product product = productMap.get(productID);
        if(product==null)
                return false;
        if(!inventoryMap.containsKey(product))
            inventoryMap.put(product,quantity);
        else{
            quantity+=inventoryMap.get(product);
            inventoryMap.put(product,quantity);
        }
        return true;
    }

    boolean updateReservedMap(String productID,int quantity){
        Product product = new Product(productID);
        if(!reservedMap.containsKey(product))
            reservedMap.put(product,quantity);
        else{
            quantity+=reservedMap.get(product);
            reservedMap.put(product,quantity);
        }
        return true;
    }

}



