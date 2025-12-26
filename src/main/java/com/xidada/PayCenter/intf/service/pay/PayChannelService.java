package com.xidada.PayCenter.intf.service.pay;


import com.xidada.PayCenter.intf.entity.PayChannelAudit;
import com.xidada.PayCenter.intf.enums.PaySourceEnum;

public interface PayChannelService {

    PayChannelAudit loadById(int id);

    int insert(PayChannelAudit payChannel);

    PayChannelAudit loadByTradeNoAndSource(String tradeNo, PaySourceEnum paySourceEnum);
}
