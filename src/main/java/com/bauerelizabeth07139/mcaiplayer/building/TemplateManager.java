package com.bauerelizabeth07139.mcaiplayer.building;

import com.bauerelizabeth07139.mcaiplayer.building.templates.*;
import net.minecraft.core.BlockPos;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class TemplateManager {
    private static TemplateManager instance;
    private final Map<String, BuildingTemplate> templates;
    private final Random random;

    private TemplateManager() {
        this.templates = new ConcurrentHashMap<>();
        this.random = new Random();
        registerAllTemplates();
    }

    public static synchronized TemplateManager getInstance() {
        if (instance == null) {
            instance = new TemplateManager();
        }
        return instance;
    }

    private void registerAllTemplates() {
        register(new WoodenCabinTemplate());
        register(new StoneHouseTemplate());
        register(new WatchtowerTemplate());
        register(new FortificationTemplate());
        register(new BridgeTemplate());
        register(new FarmPlotTemplate());
        register(new UndergroundBaseTemplate());
        register(new LighthouseTemplate());
        register(new MarketStallTemplate());
        register(new SkyPlatformTemplate());
    }

    private void register(BuildingTemplate template) {
        template.generate();
        templates.put(template.getName(), template);
    }

    public BuildingTemplate getTemplate(String name) {
        return templates.get(name);
    }

    public BuildingTemplate getRandomTemplate() {
        List<BuildingTemplate> list = new ArrayList<>(templates.values());
        return list.get(random.nextInt(list.size()));
    }

    public List<String> getAllTemplateNames() {
        return new ArrayList<>(templates.keySet());
    }

    public Collection<BuildingTemplate> getAllTemplates() {
        return Collections.unmodifiableCollection(templates.values());
    }
}
