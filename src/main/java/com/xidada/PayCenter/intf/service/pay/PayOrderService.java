package com.xidada.PayCenter.intf.service.pay;


import com.xidada.PayCenter.intf.DO.PayCallbackDO;
import com.xidada.PayCenter.intf.entity.PayOrder;
import com.xidada.PayCenter.intf.enums.BizEnum;

public interface PayOrderService {

    PayOrder loadById(int id);

    int insert(PayOrder order);

    int update(PayOrder order);

    PayOrder loadByBizIdAndBizOrderId(BizEnum bizEnum, int bizOrderId);

    boolean orderCallback(PayCallbackDO callbackDO);

}
