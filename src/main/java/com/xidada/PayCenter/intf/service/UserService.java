package com.xidada.PayCenter.intf.service;


import com.xidada.PayCenter.intf.entity.User;

public interface UserService {

    User loadById(int id);

    int insert(User user);

    int update(User user);

    User loadByName(String name);

}
