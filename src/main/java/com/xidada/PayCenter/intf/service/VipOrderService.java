package com.xidada.PayCenter.intf.service;


import com.xidada.PayCenter.intf.entity.VipOrder;

public interface VipOrderService {

    VipOrder loadById(int id);

    int insert(VipOrder order);

    int update(VipOrder order);

}
