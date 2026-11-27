package com.model2;


import java.util.List;
import com.model1.User;

public interface UserDesign {


boolean addUser(User u);

User login(String username, String password);

List<User> getAllUsers();

User getUserById(int user_id);

boolean updateUser(User u);

boolean deleteUser(int user_id);


}

