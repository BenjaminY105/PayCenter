package com.xidada.PayCenter.service.pay;

import com.xidada.PayCenter.intf.DO.PayChannelDO;
import com.xidada.PayCenter.intf.service.pay.PayStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service("weixinAppPayStrategy")
@Slf4j
public class WeixinAppPayStrategy implements PayStrategy {

    @Override
    public String pay(PayChannelDO channelDO) {
        //数据库插入source为对外支付的流水

        //具体的文档去组装

        // 签名
        return null;
    }
}
