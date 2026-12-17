package com.npclife.needs;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;

/**
 * Хранит жизненные шкалы (для игрока и NPC):
 * - thirst: 0..100 (100 = нет жажды, 0 = обезвоживание)
 * - bladder: 0..100 (0 = пусто, 100 = срочно в туалет)
 * - hygiene: 0..100 (100 = чистый, 0 = очень грязный)
 * - temperature: 0..100 (50 = комфорт, <20 = холод, >80 = жара)
 * - hunger: 0..20 (20 = 10 полных ячеек сытости; <= 12 = 4+ пустых ячейки)
 */
public class NeedsData {
    private float thirst = 100.0F;
    private float bladder = 0.0F;
    private float hygiene = 100.0F;
    private float temperature = 0.0F;
    private float hunger = 20.0F;

    public float getThirst() {
        return thirst;
    }

    public void setThirst(float thirst) {
        this.thirst = MathHelper.clamp(thirst, 0.0F, 100.0F);
    }

    public void addThirst(float delta) {
        setThirst(this.thirst + delta);
    }

    public float getBladder() {
        return bladder;
    }

    public void setBladder(float bladder) {
        this.bladder = MathHelper.clamp(bladder, 0.0F, 100.0F);
    }

    public void addBladder(float delta) {
        setBladder(this.bladder + delta);
    }

    public float getHygiene() {
        return hygiene;
    }

    public void setHygiene(float hygiene) {
        this.hygiene = MathHelper.clamp(hygiene, 0.0F, 100.0F);
    }

    public void addHygiene(float delta) {
        setHygiene(this.hygiene + delta);
    }

    public float getTemperature() {
        return temperature;
    }

    public void setTemperature(float temperature) {
        this.temperature = MathHelper.clamp(temperature, TemperatureCalculator.MIN_TEMP, TemperatureCalculator.MAX_TEMP);
    }

    public float getHunger() {
        return hunger;
    }

    public void setHunger(float hunger) {
        this.hunger = MathHelper.clamp(hunger, 0.0F, 20.0F);
    }

    public void addHunger(float delta) {
        setHunger(this.hunger + delta);
    }

    /**
     * Обновляет потребности за 1 секунду (20 тиков).
     */
    public void tickSecond(float targetBodyTemp, boolean movingFast, boolean inWater, boolean inRain) {
        // Жажда падает быстрее при жаре (>70) и быстром движении
        float heatMultiplier = this.temperature > 4.0F ? 1.6F : 1.0F;
        float moveMultiplier = movingFast ? 1.4F : 1.0F;
        addThirst(-0.08F * heatMultiplier * moveMultiplier);

        // Сытость (0..20) постепенно снижается со временем
        addHunger(-0.025F * moveMultiplier);

        // Желание в туалет растёт со временем
        addBladder(0.06F);

        // Чистота падает со временем, но в воде (без мыла) чуть отмывает до 60
        if (inWater) {
            if (this.hygiene < 60.0F) {
                addHygiene(1.5F);
            }
        } else {
            float dirtRate = movingFast ? 0.09F : 0.04F;
            if (inRain && this.hygiene > 45.0F) {
                dirtRate *= 0.5F;
            }
            addHygiene(-dirtRate);
        }

        // Температура тела плавно стремится к целевой (зависящей от среды и одежды)
        float diff = targetBodyTemp - this.temperature;
        setTemperature(this.temperature + diff * 0.12F);
    }

    public void writeNbt(NbtCompound nbt) {
        nbt.putFloat("Thirst", this.thirst);
        nbt.putFloat("Bladder", this.bladder);
        nbt.putFloat("Hygiene", this.hygiene);
        nbt.putFloat("Temperature", this.temperature);
        nbt.putFloat("Hunger", this.hunger);
    }

    public void readNbt(NbtCompound nbt) {
        if (nbt.contains("Thirst")) {
            setThirst(nbt.getFloat("Thirst"));
        }
        if (nbt.contains("Bladder")) {
            setBladder(nbt.getFloat("Bladder"));
        }
        if (nbt.contains("Hygiene")) {
            setHygiene(nbt.getFloat("Hygiene"));
        }
        if (nbt.contains("Temperature")) {
            float loadedTemp = nbt.getFloat("Temperature");
            if (loadedTemp > TemperatureCalculator.MAX_TEMP) {
                loadedTemp = (loadedTemp - 50.0F) / 5.0F;
            }
            setTemperature(loadedTemp);
        }
        if (nbt.contains("Hunger")) {
            setHunger(nbt.getFloat("Hunger"));
        }
    }
}
