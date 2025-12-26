package com.xidada.PayCenter.intf.service.pay;


import com.xidada.PayCenter.intf.DO.PayCallbackDO;
import com.xidada.PayCenter.intf.entity.PayEngine;

public interface PayEngineService {

    public int insert(PayEngine payEngine);

    public PayEngine loadById(int id);

    public int update(PayEngine payEngine);

    boolean orderCallback(PayCallbackDO callbackDO);

}
