package com.xidada.PayCenter.intf.service.pay;

import com.xidada.PayCenter.intf.DO.PayChannelDO;

public interface PayStrategy {

    String pay(PayChannelDO channelDO);

}
