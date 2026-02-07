package com.tap.fooddelivery.dao;

import com.tap.fooddelivery.model.Restaurant;
import java.util.List;

public interface RestaurantDao {
    int addRestaurant(Restaurant restaurant);
    Restaurant getRestaurant(int restaurantId);
    List<Restaurant> getAllRestaurants();
    void updateRestaurant(Restaurant restaurant);
    void deleteRestaurant(int restaurantId);
}
