public class Order {
    String id;
    int quantity;
    String productId;

    public Order(String id,int quantity,String productId){
        this.id=id;
        this.quantity=quantity;
        this.productId=productId;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }
}
