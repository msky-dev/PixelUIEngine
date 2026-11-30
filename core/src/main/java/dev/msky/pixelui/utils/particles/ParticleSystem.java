package dev.msky.pixelui.utils.particles;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.Queue;
import dev.msky.pixelui.utils.concurrency.ParallelExecutor;
import dev.msky.pixelui.utils.particles.particles.EmptyParticle;
import dev.msky.pixelui.utils.particles.particles.Particle;

import java.lang.reflect.Modifier;
import java.util.function.Consumer;

public sealed abstract class ParticleSystem<T> implements Disposable permits PrimitiveParticleSystem, SpriteParticleSystem {
    protected Class<T> dataClass;
    protected int maxParticles;
    protected int numParticles;
    protected final ObjectMap<Class, Queue<Particle<T>>> particlePools;
    protected final Consumer<Particle<T>> parallelConsumer;
    protected final ParticleUpdater<T> particleUpdater;
    protected final Array<Particle<T>> particles;
    private final ParallelExecutor parallelExecutor;
    private final boolean ownsParallelExecutor;

    protected ParticleSystem(ParticleUpdater<T> particleUpdater, int maxParticles, Class<T> dataClass, ParallelExecutor parallelExecutor) {
        this.dataClass = dataClass;
        this.numParticles = 0;
        this.maxParticles = Math.max(maxParticles, 0);
        this.particlePools = new ObjectMap<>();
        this.particles = new Array<>();
        this.ownsParallelExecutor = parallelExecutor == null;
        this.parallelExecutor = parallelExecutor != null ? parallelExecutor : new ParallelExecutor();
        this.particleUpdater = particleUpdater != null ? particleUpdater : new ParticleUpdater<T>() {
        };
        this.parallelConsumer = particle -> {
            boolean remove = !this.particleUpdater.updateParticle(particle);
            if (particle != null && remove) {
                queueParticleRemoval(particle);
            }
        };
    }

    public void update() {
        if (this.numParticles == 0) return;

        if(this.parallelExecutor != null){
            // Thread update
            this.parallelExecutor.runParallel(this.particles, this.parallelConsumer);
        }else{
            // Loop update
            for (int i = 0; i < this.particles.size; i++) {
                Particle<T> particle = particles.get(i);
                if (!particleUpdater.updateParticle(particle))
                    queueParticleRemoval(particle);
            }
        }

        // Clear DeleteQueue
        deleteQueuedParticles();
    }

    public boolean canAddParticle() {
        return numParticles < maxParticles;
    }

    public int particleCount() {
        return numParticles;
    }

    public boolean hasAnyParticles() {
        return numParticles > 0;
    }


    public void removeAllParticles() {
        for (int i = 0; i < this.particles.size; i++)
            queueParticleRemoval(this.particles.get(i));
        deleteQueuedParticles();
    }

    public int getMaxParticles() {
        return maxParticles;
    }

    public void setMaxParticles(int maxParticles) {
        this.maxParticles = Math.max(maxParticles, 0);
    }

    @Override
    public void dispose() {
        if (ownsParallelExecutor) parallelExecutor.dispose();
        removeAllParticles();
        particlePools.values().forEach(particlePool -> particlePool.clear());
        particlePools.clear();
    }

    public void forEachParticle(Consumer<Particle<T>> particleConsumer) {
        for (int i = 0; i < particles.size; i++) particleConsumer.accept(particles.get(i));
    }

    private void addParticleToPool(Class particleClass, Particle<T> particle) {
        if (!this.particlePools.containsKey(particleClass))
            this.particlePools.put(particleClass, new Queue<>());
        this.particlePools.get(particleClass).addLast(particle);
    }

    protected void addParticleToSystem(Particle<T> particle) {
        if (particle == null) return;
        particles.add(particle);
        this.numParticles++;
    }

    public void moveParticleToPosition(Particle<T> particle, int newIndex) {
        final int index = particles.indexOf(particle, true);
        if (index < 0 || index == newIndex) return;

        particles.removeIndex(index);
        if (index < newIndex) newIndex--;

        particles.insert(newIndex, particle);
    }

    public void moveParticleToFront(Particle<T> particle) {
        moveParticleToPosition(particle, 0);
    }

    public void moveParticleToEnd(Particle<T> particle) {
        moveParticleToPosition(particle, particles.size - 1);
    }


    protected void particleSetParticleData(Particle<T> particle, float x, float y, float r, float g, float b, float a, boolean visible) {
        particle.x = x;
        particle.y = y;
        particle.r = r;
        particle.g = g;
        particle.b = b;
        particle.a = a;
        particle.visible = visible;
        if (particle.data == null)
            particle.data = createDataInstance();
        if (particle.data != null)
            particleUpdater.resetParticleData(particle.data);
    }

    protected Particle<T> getParticleFromPool(Class particleClass) {
        if (!this.particlePools.containsKey(particleClass))
            this.particlePools.put(particleClass, new Queue<>());
        final Queue<Particle<T>> queue = this.particlePools.get(particleClass);
        return queue.isEmpty() ? null : queue.removeFirst();
    }

    private T createDataInstance() {
        if (dataClass == null)
            return null;
        if (dataClass.getEnclosingClass() != null && !Modifier.isStatic(dataClass.getModifiers()))
            throw new RuntimeException("Nested Particle Data classes need to be static");
        try {
            return dataClass.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            throw new RuntimeException("Class is missing default Constructor: " + dataClass.getSimpleName(), e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Array<Particle<T>> getParticles() {
        return particles;
    }

    public EmptyParticle<T> addEmptyParticle(float x, float y) {
        return addEmptyParticle(x, y, 0.5f, 0.5f, 0.5f, 1f, true);
    }

    public EmptyParticle<T> addEmptyParticle(float x, float y, float r, float g, float b, float a) {
        return addEmptyParticle(x, y, r, g, b, a, true);
    }

    public EmptyParticle<T> addEmptyParticle(float x, float y, float r, float g, float b, float a, boolean visible) {
        if (!canAddParticle())
            return null;
        EmptyParticle<T> particle = getNextEmptyParticle(x, y, r, g, b, a, visible);
        addParticleToSystem(particle);
        return particle;
    }

    private EmptyParticle<T> getNextEmptyParticle(float x, float y, float r, float g, float b, float a, boolean visible) {
        EmptyParticle<T> particle = (EmptyParticle<T>) getParticleFromPool(EmptyParticle.class);
        if (particle == null)
            particle = new EmptyParticle<>();
        this.particleSetParticleData(particle, x, y, r, g, b, a, visible);
        return particle;
    }

    private void deleteQueuedParticles() {
        Object[] particleItems = (Object[]) particles.items;
        int originalSize = particles.size;
        int writeIndex = 0;
        for (int readIndex = 0; readIndex < originalSize; readIndex++) {
            Particle<T> particle = (Particle<T>) particleItems[readIndex];
            if (particle.deletionQueued) {
                particle.deletionQueued = false;
                addParticleToPool(particle.getClass(), particle);
                numParticles--;
            } else {
                particleItems[writeIndex++] = particle;
            }
        }
        for (int i = writeIndex; i < originalSize; i++) {
            particleItems[i] = null;
        }
        particles.size = writeIndex;
    }

    private void queueParticleRemoval(Particle<T> particle) {
        if (particle == null) return;
        particle.deletionQueued = true;
    }

}
