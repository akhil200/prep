public class RestaurantService{
    Restaurant restuarant;

    OrderStatus notifyRestaurant(Order order){
        //validate order and prepare dish and hand it over to delivery partner
        bool flag=true;
        if(flag)
            return CONFIRMED;
        else    
            return REJECTED_BY_RESTAURANT;
    };
}