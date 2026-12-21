package ru.auracode.aurapassport.manager;

import org.bukkit.entity.Player;
import ru.auracode.aurapassport.AuraPassport;
import ru.auracode.aurapassport.model.DemandRequest;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DemandService {
    private final AuraPassport plugin;
    private final Map<UUID, DemandRequest> requests = new HashMap<>();

    public DemandService(AuraPassport plugin) {
        this.plugin = plugin;
    }

    public void create(Player officer, Player target) {
        this.requests.put(target.getUniqueId(), new DemandRequest(officer.getUniqueId(), target.getUniqueId(), System.currentTimeMillis()));
    }

    public DemandRequest get(UUID target, UUID officer) {
        DemandRequest request = this.requests.get(target);
        if (request == null || !request.getOfficer().equals(officer)) {
            return null;
        }
        return request;
    }

    public boolean isExpired(DemandRequest request) {
        long timeout = Math.max(5L, this.plugin.getConfig().getLong("police.demand-timeout-seconds", 60L)) * 1000L;
        return System.currentTimeMillis() - request.getCreatedAt() > timeout;
    }

    public void remove(UUID target) {
        this.requests.remove(target);
    }

    public void handleQuit(UUID player) {
        this.requests.remove(player);
        this.requests.values().removeIf(request -> request.getOfficer().equals(player));
    }

    public void clear() {
        this.requests.clear();
    }
}
