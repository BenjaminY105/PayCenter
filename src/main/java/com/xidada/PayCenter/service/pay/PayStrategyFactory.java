package com.xidada.PayCenter.service.pay;

import com.xidada.PayCenter.intf.enums.PayChannelEnum;
import com.xidada.PayCenter.intf.enums.PayMethodEnum;
import com.xidada.PayCenter.intf.service.pay.PayStrategy;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.stereotype.Service;

@Service
public class PayStrategyFactory implements BeanFactoryAware {

    private BeanFactory beanFactory;

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    public PayStrategy getStrategy(PayChannelEnum payChannelEnum, PayMethodEnum payMethodEnum){
        if(payChannelEnum == PayChannelEnum.Alipay && payMethodEnum == PayMethodEnum.PagePay){
             return (AlipayPagePayStrategy) beanFactory.getBean("alipayPagePayStrategy");
        }

        if(payChannelEnum == PayChannelEnum.WeiXin && payMethodEnum == PayMethodEnum.AccountPay){
            return (WeixinAppPayStrategy) beanFactory.getBean("weixinAppPayStrategy");
        }

        return  null;
    }

}
