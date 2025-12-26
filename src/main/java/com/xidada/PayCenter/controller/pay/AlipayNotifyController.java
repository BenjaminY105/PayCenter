package com.xidada.PayCenter.controller.pay;


import com.xidada.PayCenter.controller.BaseController;
import com.xidada.PayCenter.controller.utils.IPUtil;
import com.xidada.PayCenter.intf.DO.PayCallbackDO;
import com.xidada.PayCenter.intf.entity.PayChannelAudit;
import com.xidada.PayCenter.intf.enums.PaySourceEnum;
import com.xidada.PayCenter.intf.service.pay.PayChannelService;
import com.xidada.PayCenter.intf.service.pay.PayEngineService;
import com.xidada.PayCenter.intf.service.pay.PayUnipayService;
import com.xidada.PayCenter.intf.utils.HttpClientUtils;
import com.xidada.PayCenter.intf.utils.idempotent.Idempotent;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Controller
@RequestMapping("/pay/notify")
@Slf4j
public class AlipayNotifyController extends BaseController {

    @Resource
    private PayChannelService payChannelService;
    @Resource
    private PayEngineService payEngineService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;


    @PostMapping("/alipay")
    @ResponseBody
    @Idempotent(key = "out_trade_no", message = "success")
    public String pay( HttpServletRequest request) throws Exception {
        log.info("alipay  notify"  );

        //1 接收参数
        Map<String, String> params = getRequestMap(request.getParameterMap());
        String outTradeNo = params.get("trade_no");
        String tradeNo = params.get("out_trade_no");
        String sign = params.get("sign");
        String status = params.get("trade_status");
        BigDecimal amount = new BigDecimal(params.get("total_fee"));

        //2 验签()
        //3 加定时任务 与channel表每分钟 查漏单
        //stringRedisTemplate.opsForValue().set("ChannelNotify:" + tradeNo, tradeNo , 5, TimeUnit.MINUTES );


        //3 幂等[非严格幂等]业务处理 amount  插流水
        if(StringUtils.equals(status, "TRADE_SUCCESS")){

            //1 判断有没有已经回调成功 ，直接返回{非严格幂等}
            PayChannelAudit audit = payChannelService.loadByTradeNoAndSource(tradeNo, PaySourceEnum.AsynIn );
            if(audit != null){
                log.info("tradeNo has already payed");
                return  SUCCESS; // 告诉对方不要再发了
            }

            // 2 有没有出去的流水
            PayChannelAudit auditOut = payChannelService.loadByTradeNoAndSource(tradeNo, PaySourceEnum.Out);
            if(auditOut == null){
                return SUCCESS;
            }

            //判断一下金额

            //插流水
            auditOut.setSource(PaySourceEnum.AsynIn.getId());
            auditOut.setOutTradeNo(outTradeNo);
            auditOut.setUserIp(IPUtil.getRequestIP(request));
            payChannelService.insert(auditOut);

            //5 往上层回调 -》unipay
            PayCallbackDO callbackDO = new PayCallbackDO();
            callbackDO.setOrderId(auditOut.getOrderId());
            callbackDO.setKeyId(auditOut.getEngineId());
            callbackDO.setPayed(true);

            //MQ方式
//            ProducerRecord<String, Object> kafkaMessage =  new ProducerRecord<String, Object>("kf-channel-engine", callbackDO);
//            KafkaProducer<String, Object> producer = new KafkaProducer<String, Object>(props);
//            Future<RecordMetadata> metadataFuture = producer.send(kafkaMessage);
            //return SUCCESS;
            return payEngineService.orderCallback(callbackDO)?SUCCESS:FAIL;
        }


        return SUCCESS;

    }

    public Map<String, String> getRequestMap(Map<String, String[]> parameterMap) {
        Iterator<String> iter = parameterMap.keySet().iterator();
        Map<String, String> tempMap = new HashMap<String, String>();
        while (iter.hasNext()) {
            String key = (String) iter.next();
            Object value = parameterMap.get(key);
            if (value != null && value.getClass().isArray()) {
                Object[] objs = (Object[]) value;
                if (objs.length > 0) {
                    try {
                        tempMap.put(key, objs[0].toString());
                    } catch (Exception e) {
                        log.error("111",e);
                        return tempMap;
                    }
                }
            } else {
                try {
                    tempMap.put(key, value.toString());
                } catch (Exception e) {
                    log.error("111",e);
                    return tempMap;
                }
            }
        }
        return tempMap;
    }


    public static void main(String[] args) {
        Map<String, String> map = new HashMap<String, String>();
        map.put("total_fee", "98");
        map.put("out_trade_no", "20251205164154121398");
        map.put("trade_no", "test");
        map.put("buyer_id", "28");
        map.put("use_coupon", "N");
        map.put("notify_time", "2016-03-10 18:01:47");
        map.put("subject", "订单号:1");
        map.put("sign_type", "MD5");
        map.put("is_total_fee_adjust", "N") ;
        map.put("notify_type", "trade_status_sync");
        map.put("gmt_payment", "2016-03-10 18:01:46");
        map.put("trade_status", "TRADE_SUCCESS");
        map.put("discount", "0.00");
        map.put("sign", "da913f731836df2c4df46eb3edd49767");
        map.put("buyer_email", "15996213405");
        map.put("gmt_create", "2016-03-10 18:01:42");
        map.put("price", "30");
        map.put("quantity", "1");
        map.put("seller_id", "1320328101");
        map.put("notify_id", "61c8ce2e99c1419d3474099cb6e40dakee");
        map.put("seller_email", "liuwei@ijiangke.com");
        map.put("payment_type", "1");

        String ret = HttpClientUtils.executePostHttpClient("http://127.0.0.1:8080/pay/notify/alipay", map, "utf-8");
        System.out.println(ret);
    }

}
