package com.github.eutkin.sakuga.state.internal;

import com.github.eutkin.sakuga.domain.Attribute;
import com.github.eutkin.sakuga.state.AttributeState;
import io.micronaut.context.annotation.Requires;
import jakarta.inject.Singleton;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Singleton
@Requires(missingBeans = AttributeState.class)
public class MockAttributeState implements AttributeState {

    private final AtomicReference<List<Attribute>> attributesRef = new AtomicReference<>(
            List.of(
                    new Attribute("type", "string"),
                    new Attribute("channel", "string"),
                    new Attribute("amount", "float")
            )
    );

    @Override
    public List<Attribute> attributes() {
        return this.attributesRef.get();
    }
}
