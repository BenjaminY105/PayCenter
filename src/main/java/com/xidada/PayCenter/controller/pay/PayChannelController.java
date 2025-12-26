package com.xidada.PayCenter.controller.pay;


import com.xidada.PayCenter.controller.BaseController;
import com.xidada.PayCenter.controller.utils.UserUtils;
import com.xidada.PayCenter.intf.DO.PayChannelDO;
import com.xidada.PayCenter.intf.DO.PayUnipayDO;
import com.xidada.PayCenter.intf.DO.ResponseDO;
import com.xidada.PayCenter.intf.entity.PayOrder;
import com.xidada.PayCenter.intf.entity.PayUnipay;
import com.xidada.PayCenter.intf.enums.OrderStatusEnum;
import com.xidada.PayCenter.intf.enums.PayChannelEnum;
import com.xidada.PayCenter.intf.enums.PayMethodEnum;
import com.xidada.PayCenter.intf.service.pay.PayOrderService;
import com.xidada.PayCenter.intf.service.pay.PayStrategy;
import com.xidada.PayCenter.intf.service.pay.PayUnipayService;
import com.xidada.PayCenter.service.pay.AlipayPagePayStrategy;
import com.xidada.PayCenter.service.pay.PayStrategyFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;

@Controller
@RequestMapping("/pay/channel")
@Slf4j
public class PayChannelController extends BaseController {

    @Resource
    private PayOrderService payOrderService;
    @Resource
    private PayUnipayService payUnipayService;
    @Resource
    private PayStrategyFactory payStrategyFactory;



    @PostMapping("/ajax/toPay")
    @ResponseBody
    public ResponseDO pay(PayChannelDO channelDO, HttpServletRequest request) throws Exception {
        log.info("to pay channel , channel =:" +  channelDO );

        //2 已经明确payWay 支付渠道、支付方式
        PayChannelEnum payChannelEnum = PayChannelEnum.getById(channelDO.getPayChannel());
        PayMethodEnum payMethodEnum = PayMethodEnum.getById(channelDO.getPayMethod());

        PayStrategy strategy = payStrategyFactory.getStrategy(payChannelEnum, payMethodEnum);

        String url = strategy.pay(channelDO);

        return ResponseDO.success(url);

    }




}
