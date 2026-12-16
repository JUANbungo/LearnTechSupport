package com.learntech.engine;

import com.learntech.model.SystemState;
import com.learntech.scenarios.Scenario;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The heart of the simulation: owns the SystemState, applies scenario setup
 * and answers connectivity questions for the command parser. It never touches
 * the real operating system.
 */
public class SimulationEngine {

    public final SystemState state = SystemState.defaultWorkstation();
    public Scenario scenario;

    /** DNS records known to the simulated corporate / internet DNS namespace. */
    private static final Map<String, String> DNS_RECORDS = new LinkedHashMap<>();
    static {
        DNS_RECORDS.put("www.google.com", "142.250.74.68");
        DNS_RECORDS.put("google.com", "142.250.74.68");
        DNS_RECORDS.put("fileserver01.corp.local", "192.168.1.10");
        DNS_RECORDS.put("printserver01.corp.local", "192.168.1.11");
        DNS_RECORDS.put("intranet.corp.local", "192.168.1.15");
        DNS_RECORDS.put("update.microsoft.com", "20.42.65.92");
    }

    public SystemState.Adapter adapter() {
        return state.adapter;
    }

    /** The office LAN is 192.168.1.0/24; any address in that range is considered valid. */
    public boolean hasValidLanIp() {
        return adapter().ipAddress.startsWith("192.168.1.");
    }

    public boolean hasApipa() {
        return adapter().ipAddress.startsWith("169.254.");
    }

    public boolean gatewayReachable() {
        return adapter().linkUp && hasValidLanIp() && !adapter().defaultGateway.isEmpty();
    }

    public boolean internetReachable() {
        return gatewayReachable();
    }

    /** A DNS server only answers if it is a live one and the gateway is reachable. */
    public boolean dnsServerReachable() {
        String dns = adapter().dnsServer;
        return gatewayReachable() && (dns.equals("192.168.1.1") || dns.equals("8.8.8.8"));
    }

    public boolean isServiceRunning(String key) {
        SystemState.ServiceInfo svc = state.services.get(key);
        return svc != null && svc.running;
    }

    /** Resolves a name through cache and the configured DNS server, mutating the cache. */
    public String resolveName(String name) {
        String n = name.toLowerCase();
        if (!isServiceRunning("dnscache")) {
            return null;
        }
        if (state.negativeDnsCache.contains(n)) {
            return null;
        }
        String cached = state.dnsCache.get(n);
        if (cached != null) {
            return cached;
        }
        if (!dnsServerReachable()) {
            return null;
        }
        String ip = DNS_RECORDS.get(n);
        if (ip != null) {
            state.dnsCache.put(n, ip);
            return ip;
        }
        state.negativeDnsCache.add(n);
        return null;
    }

    public boolean isIpLiteral(String target) {
        String[] parts = target.split("[.]");
        if (parts.length != 4) {
            return false;
        }
        for (String p : parts) {
            if (p.isEmpty() || p.length() > 3) {
                return false;
            }
            for (char c : p.toCharArray()) {
                if (c < '0' || c > '9') {
                    return false;
                }
            }
        }
        return true;
    }

    /** Can this workstation reach the given IP address right now? */
    public boolean hostReachable(String ip) {
        if (ip == null) {
            return false;
        }
        if (!hasValidLanIp()) {
            return false;
        }
        if (ip.startsWith("192.168.1.")) {
            return adapter().linkUp;
        }
        return gatewayReachable();
    }

    /** Compact, structured summary of the current state, used as AI context. */
    public String stateSummary() {
        SystemState.Adapter a = adapter();
        SystemState.ProcessInfo top = null;
        for (SystemState.ProcessInfo p : state.processes) {
            if (top == null || p.cpuPercent > top.cpuPercent) {
                top = p;
            }
        }
        return "Hostname: " + state.hostname
            + "; Link: " + (a.linkUp ? "connected" : "disconnected")
            + "; IPv4: " + (a.ipAddress.isEmpty() ? "(none)" : a.ipAddress)
            + "; Mask: " + (a.subnetMask.isEmpty() ? "(none)" : a.subnetMask)
            + "; Gateway: " + (a.defaultGateway.isEmpty() ? "(none)" : a.defaultGateway)
            + "; DNS server: " + (a.dnsServer.isEmpty() ? "(none)" : a.dnsServer)
            + "; DHCP enabled: " + a.dhcpEnabled
            + "; Print Spooler running: " + isServiceRunning("spooler")
            + "; Top CPU process: " + (top == null ? "n/a" : top.name + " at " + top.cpuPercent + "%")
            + "; DNS cache entries: " + state.dnsCache.size();
    }
}
