package com.xidada.PayCenter.intf.service.pay;


import com.xidada.PayCenter.intf.DO.PayCallbackDO;
import com.xidada.PayCenter.intf.entity.PayUnipay;

public interface PayUnipayService {

     PayUnipay loadById(int id);

     int insert(PayUnipay payUnipay);

     int update(PayUnipay payUnipay);

     boolean orderCallback(PayCallbackDO callbackDO);
}
