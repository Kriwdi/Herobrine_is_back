package hu.kriwdi.herobrine.client.rig;

import net.minecraft.client.model.geom.ModelPart;

import java.util.HashMap;
import java.util.Map;

/** Modellrészek gyorsítótárazott elérése útvonallal ("body/tendril_0"). */
public final class RigParts {
	private final ModelPart root;
	private final Map<String, ModelPart> cache = new HashMap<>();

	public RigParts(ModelPart root) {
		this.root = root;
	}

	public ModelPart get(String path) {
		ModelPart part = cache.get(path);
		if (part == null) {
			part = root;
			for (String name : path.split("/")) part = part.getChild(name);
			cache.put(path, part);
		}
		return part;
	}
}
