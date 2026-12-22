package com.cherrybxrry.inflatablemobgirls.util.model;

import net.minecraft.client.model.geom.ModelPart;

import java.util.HashMap;
import java.util.Map;

public final class DynamicModelParts {
    private final ModelPart root;
    private final Map<String, String> parentByName;
    private final Map<String, ModelPart> cache = new HashMap<>();

    public DynamicModelParts(ModelPart bakedRoot, Map<String, String> parentByName) {
        this.root = bakedRoot.getChild("root");
        this.parentByName = parentByName;
        this.cache.put("root", this.root);
    }

    public ModelPart get(String name) {
        ModelPart cached = cache.get(name);
        if (cached != null) {
            return cached;
        }

        ModelPart resolved = resolve(name);
        cache.put(name, resolved);
        return resolved;
    }

    private ModelPart resolve(String name) {
        if ("root".equals(name)) {
            return root;
        }

        String parentName = parentByName.get(name);
        if (parentName == null) {
            throw new IllegalStateException("Missing parent for model part: " + name);
        }

        ModelPart parent = get(parentName);
        ModelPart child = parent.getChild(name);

        if (child == null) {
            throw new IllegalStateException(
                    "Missing child '" + name + "' under parent '" + parentName + "'"
            );
        }

        return child;
    }

    public ModelPart root() {
        return root;
    }
}
