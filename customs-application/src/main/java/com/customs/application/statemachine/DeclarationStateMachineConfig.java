package com.customs.application.statemachine;

import com.customs.common.enums.DeclarationEvent;
import com.customs.common.enums.DeclarationState;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.EnumStateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;

import java.util.EnumSet;

import static com.customs.common.enums.DeclarationEvent.*;
import static com.customs.common.enums.DeclarationState.*;

@Configuration
@EnableStateMachineFactory
public class DeclarationStateMachineConfig
        extends EnumStateMachineConfigurerAdapter<DeclarationState, DeclarationEvent> {

    @Override
    public void configure(StateMachineStateConfigurer<DeclarationState, DeclarationEvent> states) throws Exception {
        states.withStates()
                .initial(DRAFT)
                .end(COMPLETED)
                .states(EnumSet.allOf(DeclarationState.class));
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<DeclarationState, DeclarationEvent> transitions) throws Exception {
        transitions
                .withExternal().source(DRAFT).target(SUBMITTED).event(SUBMIT)
                .and()
                .withExternal().source(SUBMITTED).target(ACCEPTED).event(ACCEPT)
                .and()
                .withExternal().source(SUBMITTED).target(REJECTED).event(REJECT)
                .and()
                .withExternal().source(ACCEPTED).target(INSPECTING).event(START_INSPECT)
                .and()
                .withExternal().source(ACCEPTED).target(RELEASED).event(RELEASE)
                .and()
                .withExternal().source(INSPECTING).target(HELD).event(HOLD)
                .and()
                .withExternal().source(INSPECTING).target(RELEASED).event(RELEASE)
                .and()
                .withExternal().source(HELD).target(INSPECTING).event(UNHOLD)
                .and()
                .withExternal().source(RELEASED).target(COMPLETED).event(COMPLETE)
                .and()
                .withExternal().source(REJECTED).target(SUBMITTED).event(RESUBMIT);
    }
}
