package com.xidada.PayCenter.service.pay;


import com.xidada.PayCenter.intf.entity.PayChannelAudit;
import com.xidada.PayCenter.intf.enums.PaySourceEnum;
import com.xidada.PayCenter.intf.mapper.PayChannelMapper;
import com.xidada.PayCenter.intf.service.pay.PayChannelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class PayChannelServiceImpl implements PayChannelService {
    private static final Logger log =  LoggerFactory.getLogger(PayChannelServiceImpl.class);

    @Resource
    private PayChannelMapper payChannelMapper;



    @Override
    public PayChannelAudit loadById(int id) {
        return payChannelMapper.loadById(id);
    }

    @Override
    public int insert( PayChannelAudit payChannelAudit) {
        return payChannelMapper.insert(payChannelAudit);
    }

    @Override
    public PayChannelAudit loadByTradeNoAndSource(String tradeNo, PaySourceEnum paySourceEnum) {
        return payChannelMapper.loadByTradeNoAndSource(tradeNo, paySourceEnum.getId());
    }


}
