package com.npclife.social;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.MathHelper;

/**
 * Направленная запись отношений от одного персонажа (или игрока) к другому.
 */
public final class RelationshipEntry {
    private boolean friend;
    private boolean enemy;
    private int enemyScore; // 0..20 (растёт только у жертвы)
    private boolean inRelationship;
    private boolean close;
    private int closeScore; // 0..20 (при взаимном 20 активируется "Близкие")

    public RelationshipEntry() {
    }

    public boolean isFriend() {
        return friend;
    }

    public void setFriend(boolean friend) {
        this.friend = friend;
    }

    public boolean isEnemy() {
        return enemy;
    }

    public void setEnemy(boolean enemy) {
        this.enemy = enemy;
    }

    public int getEnemyScore() {
        return enemyScore;
    }

    public void setEnemyScore(int enemyScore) {
        this.enemyScore = MathHelper.clamp(enemyScore, 0, 20);
    }

    public boolean isInRelationship() {
        return inRelationship;
    }

    public void setInRelationship(boolean inRelationship) {
        this.inRelationship = inRelationship;
        if (inRelationship) {
            this.friend = true;
        }
    }

    public boolean isClose() {
        return close;
    }

    public void setClose(boolean close) {
        this.close = close;
    }

    public int getCloseScore() {
        return closeScore;
    }

    public void setCloseScore(int closeScore) {
        this.closeScore = MathHelper.clamp(closeScore, 0, 20);
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putBoolean("Friend", friend);
        nbt.putBoolean("Enemy", enemy);
        nbt.putInt("EnemyScore", enemyScore);
        nbt.putBoolean("InRelationship", inRelationship);
        nbt.putBoolean("Close", close);
        nbt.putInt("CloseScore", closeScore);
        return nbt;
    }

    public static RelationshipEntry fromNbt(NbtCompound nbt) {
        RelationshipEntry e = new RelationshipEntry();
        e.friend = nbt.getBoolean("Friend");
        e.enemy = nbt.getBoolean("Enemy");
        e.enemyScore = MathHelper.clamp(nbt.getInt("EnemyScore"), 0, 20);
        e.inRelationship = nbt.getBoolean("InRelationship");
        if (e.inRelationship) {
            e.friend = true;
        }
        e.close = nbt.getBoolean("Close");
        e.closeScore = MathHelper.clamp(nbt.getInt("CloseScore"), 0, 20);
        return e;
    }

    public void writePacket(PacketByteBuf buf) {
        buf.writeBoolean(friend);
        buf.writeBoolean(enemy);
        buf.writeVarInt(enemyScore);
        buf.writeBoolean(inRelationship);
        buf.writeBoolean(close);
        buf.writeVarInt(closeScore);
    }

    public static RelationshipEntry readPacket(PacketByteBuf buf) {
        RelationshipEntry e = new RelationshipEntry();
        e.friend = buf.readBoolean();
        e.enemy = buf.readBoolean();
        e.enemyScore = buf.readVarInt();
        e.inRelationship = buf.readBoolean();
        e.close = buf.readBoolean();
        e.closeScore = buf.readVarInt();
        return e;
    }
}
