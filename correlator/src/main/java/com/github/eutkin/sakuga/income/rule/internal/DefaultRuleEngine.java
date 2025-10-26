package com.github.eutkin.sakuga.income.rule.internal;

import com.github.eutkin.sakuga.domain.Attribute;
import com.github.eutkin.sakuga.domain.Rule;
import com.github.eutkin.sakuga.income.rule.RuleEngine;
import com.github.eutkin.sakuga.interpret.Interpreter;
import com.github.eutkin.sakuga.state.RuleState;
import jakarta.inject.Provider;
import jakarta.inject.Singleton;
import lombok.extern.log4j.Log4j2;

import java.util.Map;
import java.util.Optional;

import static com.github.eutkin.sakuga.logging.Logging.TRANSACTION_MARKER;
import static com.github.eutkin.sakuga.logging.Logging.logging;

@Singleton
@Log4j2
public class DefaultRuleEngine implements RuleEngine {

    private final RuleState ruleState;

    private final Provider<Interpreter> interpreterProvider;

    public DefaultRuleEngine(RuleState ruleState, Provider<Interpreter> interpreterProvider) {
        this.ruleState = ruleState;
        this.interpreterProvider = interpreterProvider;
    }

    @Override
    public Optional<Rule> run(Map<String, Object> event) {
        for (Rule rule : this.ruleState.rules()) {
            try {
                Boolean result = this.interpretRule(rule, event);
                logging("Transaction processed by rule")
                        .with("rule_id", rule.id())
                        .with("rule_name", rule.name())
                        .with("id", event.get(Attribute.ID))
                        .with("result", result)
                        .level(log.atDebug())
                        .withMarker(TRANSACTION_MARKER);
                if (result) {
                    return Optional.of(rule);
                }
            } catch (Exception ex) {
                logging("Rule was crashed")
                        .with("rule_id", rule.id())
                        .with("rule_name", rule.name())
                        .with("id", event.get(Attribute.ID))
                        .level(log.atDebug())
                        .withMarker(TRANSACTION_MARKER)
                        .withThrowable(ex);
            }
        }
        return Optional.empty();
    }

    private Boolean interpretRule(Rule rule, Map<String, Object> event) {
        return this.interpreterProvider.get().interpret(event, rule.condition());
    }

}
