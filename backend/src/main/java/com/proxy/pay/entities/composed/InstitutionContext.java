package com.proxy.pay.entities.composed;



import com.proxy.pay.entities.InsFinEntity;
import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class InstitutionContext {
    private InsFinEntity insFinProvider;
    private InsFinEntity insFinReceiver;
    private InsFinEntity instExploitant;
    private boolean onus;
}
