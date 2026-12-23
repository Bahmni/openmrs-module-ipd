package org.openmrs.module.ipd.api.configuration;

import org.bahmni.module.bahmnicommons.api.configuration.ModuleAppConfig;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class IpdModuleAppConfig implements ModuleAppConfig {
    @Override
    public String getModuleName() {
        return "ipd";
    }

    @Override
    public List<String> getGlobalAppProperties() {
        return Collections.singletonList("ipd.shiftDetails");
    }
}
