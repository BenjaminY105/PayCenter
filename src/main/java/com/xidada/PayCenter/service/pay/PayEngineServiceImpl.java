package com.xidada.PayCenter.service.pay;


import com.xidada.PayCenter.intf.DO.PayCallbackDO;
import com.xidada.PayCenter.intf.entity.PayEngine;
import com.xidada.PayCenter.intf.enums.EngineStatusEnum;
import com.xidada.PayCenter.intf.enums.EngineTypeEnum;
import com.xidada.PayCenter.intf.enums.OrderStatusEnum;
import com.xidada.PayCenter.intf.mapper.PayEngineMapper;
import com.xidada.PayCenter.intf.service.pay.PayEngineService;
import com.xidada.PayCenter.intf.service.pay.PayUnipayService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Service
public class PayEngineServiceImpl implements PayEngineService {
    private static final Logger log = LoggerFactory.getLogger(PayEngineServiceImpl.class);

    @Resource
    private PayEngineMapper payEngineMapper;

    @Resource
    private PayUnipayService payUnipayService;

    @Override
    public int insert(PayEngine payEngine) {
        return payEngineMapper.insert(payEngine);
    }

    @Override
    public PayEngine loadById(int id) {
        return payEngineMapper.loadById(id);
    }

    @Override
    public int update(PayEngine payEngine) {
        return payEngineMapper.update(payEngine);
    }

    /**
     *     @KafkaListener(topics = "")
     * @param callbackDO
     * @return
     */
    @Override
    @KafkaListener(topics = "")
    public boolean orderCallback(PayCallbackDO callbackDO) {

        //1 查一下engineId
        //consumer.ack

        PayEngine totalEngine = loadById(callbackDO.getKeyId());
        if (totalEngine == null) {
            return true;
        }
        //先子指令 后主指令
        updateStatusByMainEngineId(callbackDO.getKeyId(), OrderStatusEnum.PaySuccess, "");

        callbackDO.setKeyId(totalEngine.getUnipayId());
        //1 com.ack

        return payUnipayService.orderCallback(callbackDO);
    }

    private int updateStatusByMainEngineId(int engineId, OrderStatusEnum orderStatusEnum, String userIp) {
        //1 通过主指令查子指令
        List<PayEngine> engineList = getSubEngineList(engineId);
        //2 对子指令，进行更新
        if (engineList != null) {
            for (PayEngine tempEngine : engineList) {
                tempEngine.setStatus(orderStatusEnum.getId());
                //desc
                tempEngine.setDesc(getDesc(tempEngine.getEngineType(), orderStatusEnum, tempEngine.getAmount()));
                // 使用券
                if (tempEngine.getEngineType() == EngineTypeEnum.CouponCommand.getId()) {
                    //解冻、消耗/扣减 【事务+分布式事务的考点  -》定时任务来解耦】

                }
//                if(tempEngine.getEngineType() == EngineTypeEnum.ThirdPartPayCommand.getId()){
//
//                }
                //都要更新状态
                update(tempEngine);
            }
        }
        //3 对主指令更新status
        //更新主引擎的状态
        PayEngine engine = new PayEngine();
        engine.setId(engineId);
        engine.setDesc(getDesc(0, orderStatusEnum, null));
        engine.setStatus(orderStatusEnum.getId());
        return update(engine);


    }

    private String getDesc(int engineType, OrderStatusEnum orderStatusEnum, BigDecimal amount) {
        String desc = orderStatusEnum.getName();
        if (orderStatusEnum == OrderStatusEnum.PaySuccess) {
            switch (engineType) {
                case 0:
                    desc = orderStatusEnum.getName();
                    break;
                case 1:
                    desc = EngineStatusEnum.CouponUsed.getName();
                    break;
                case 2:
                    desc = EngineStatusEnum.AmountReduce.getName();
                    break;
                case 3:
                    desc = EngineStatusEnum.ThirdPartPaySuccess.getName();
                    break;
                default:
                    desc = orderStatusEnum.getName();
                    break;
            }
        } else if (orderStatusEnum == OrderStatusEnum.PayFail) {
            switch (engineType) {
                case 0:
                    desc = orderStatusEnum.getName();
                    break;
                case 1:
                    desc = EngineStatusEnum.CouponUsed.getName();
                    break;
                case 2:
                    desc = EngineStatusEnum.AmountResume.getName();
                    break;
                case 3:
                    desc = EngineStatusEnum.ThirdPartPayFail.getName();
                    break;
                default:
                    desc = orderStatusEnum.getName();
                    break;
            }
        }
        if (amount != null) {
            desc = desc.replace("%s", amount.toString());
        }
        return desc;
    }


    private List<PayEngine> getSubEngineList(int mainEngineId) {
        return payEngineMapper.getSubEngineList(mainEngineId);
    }
}


