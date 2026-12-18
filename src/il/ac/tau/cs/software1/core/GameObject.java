package il.ac.tau.cs.software1.core;

import java.util.ArrayList;
import java.util.List;

import il.ac.tau.cs.software1.components.*;
import il.ac.tau.cs.software1.framework.*;

public abstract class GameObject {

	// Every game object has a transform and a velocity, so these two components have fields
	// (and getters) of their own. All the other components are optional: they are added
	// with addComponent, and looked up with getComponent.
	protected TransformComponent transformComponent = new TransformComponent();
	protected VelocityComponent velocityComponent = new VelocityComponent();

	private List<IComponent> components = new ArrayList<>();

	private boolean shouldDelete = false;

	public GameObject() {
		addComponent(transformComponent);
		addComponent(velocityComponent);
	}

	public abstract void update();

	public void render() {
		ImageComponent imageComponent = getComponent(ImageComponent.class);
		if (imageComponent != null) {
			Renderer.getInstance().drawRectangle(imageComponent.imageName, transformComponent.position, transformComponent.scale, imageComponent.depth);
		}
	}

	// Adds the given component to this object
	public void addComponent(IComponent component) {
		components.add(component);
	}

	// Returns the first component of this object (in the order in which the components were
	// added) that is an instance of the given type, or null if there is no such component
	public <T extends IComponent> T getComponent(Class<T> type) {
		for (IComponent component : components) {
			if (type.isInstance(component)) {
				return type.cast(component);
			}
		}
		return null;
	}

	public TransformComponent getTransformComponent() {
		return transformComponent;
	}

	public VelocityComponent getVelocityComponent() {
		return velocityComponent;
	}

	public void onHit(GameObject other) {
	}

	public void destroy() {
		shouldDelete = true;
	}

	public boolean getShouldDelete() {
		return shouldDelete;
	}

}
