package org.openmrs.module.ipd.api.configuration;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class IpdModuleAppConfigTest {

    private final IpdModuleAppConfig ipdModuleAppConfig = new IpdModuleAppConfig();

    @Test
    public void shouldReturnIpdAsModuleName() {
        assertEquals("ipd", ipdModuleAppConfig.getModuleName());
    }

    @Test
    public void shouldExposeShiftDetailsAsGlobalAppProperty() {
        List<String> properties = ipdModuleAppConfig.getGlobalAppProperties();
        assertEquals(1, properties.size());
        assertTrue(properties.contains("ipd.shiftDetails"));
    }
}
