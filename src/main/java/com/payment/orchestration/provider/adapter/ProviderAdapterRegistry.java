package com.payment.orchestration.provider.adapter;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Auto-discovers all {@link PaymentProviderAdapter} beans and indexes them by providerCode.
 * Adding a new provider adapter requires only implementing the interface and marking it @Component.
 */
@Service
public class ProviderAdapterRegistry {

    private final Map<String, PaymentProviderAdapter> adapters;

    public ProviderAdapterRegistry(List<PaymentProviderAdapter> adapters) {
        this.adapters = adapters.stream()
                .collect(Collectors.toMap(
                        PaymentProviderAdapter::providerCode,
                        Function.identity()
                ));
    }

    public PaymentProviderAdapter get(String providerCode) {
        PaymentProviderAdapter adapter = adapters.get(providerCode);
        if (adapter == null) {
            throw new BusinessException(
                    ErrorCode.PROVIDER_ADAPTER_NOT_FOUND,
                    "No adapter registered for provider: " + providerCode
            );
        }
        return adapter;
    }

    public boolean supports(String providerCode) {
        return adapters.containsKey(providerCode);
    }
}
