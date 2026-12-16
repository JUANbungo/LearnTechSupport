package com.learntech.commands;

import com.learntech.engine.SimulationEngine;
import com.learntech.model.SystemState;

/**
 * The simulated command prompt. Every command is answered from the live
 * simulation state and, where appropriate, mutates it. Nothing here is
 * pre-canned random text and nothing touches the real operating system.
 */
public class CommandParser {

    private final SimulationEngine engine;

    public CommandParser(SimulationEngine engine) {
        this.engine = engine;
    }

    public CommandResult execute(String raw) {
        CommandResult r = new CommandResult();
        String line = raw.trim();
        if (line.isEmpty()) {
            r.summary = "empty";
            return r;
        }
        String lower = line.toLowerCase();
        if (lower.equals("help") || lower.equals("?")) { help(r); return r; }
        if (lower.startsWith("ipconfig")) { ipconfig(line, r); return r; }
        if (lower.startsWith("ping ")) { ping(arg(line), r); return r; }
        if (lower.equals("ping")) { r.line("Usage: ping <hostname or IP>"); return r; }
        if (lower.startsWith("nslookup")) { nslookup(arg(line), r); return r; }
        if (lower.startsWith("tracert")) { tracert(arg(line), r); return r; }
        if (lower.equals("hostname")) { r.line(engine.state.hostname); r.summary = "queried hostname"; return r; }
        if (lower.equals("whoami")) { r.line("desktop-104/" + engine.state.loggedInUser); r.summary = "queried current user"; return r; }
        if (lower.equals("systeminfo")) { systeminfo(r); return r; }
        if (lower.startsWith("tasklist")) { tasklist(r); return r; }
        if (lower.startsWith("taskkill")) { taskkill(line, r); return r; }
        if (lower.startsWith("sfc")) { sfc(r); return r; }
        if (lower.startsWith("dism")) { dism(line, r); return r; }
        if (lower.startsWith("net start") || lower.startsWith("net stop")) { netStartStop(line, r); return r; }
        if (lower.startsWith("sc query")) { scQuery(line, r); return r; }
        if (lower.startsWith("netsh")) { netsh(line, r); return r; }
        if (lower.startsWith("printer")) { printer(line, r); return r; }
        r.line("'" + firstWord(line) + "' is not recognized as an internal or external command,");
        r.line("operable program or batch file.");
        r.line("Type HELP to see the commands available in this lab.");
        r.summary = "unknown command";
        return r;
    }

    // ------------------------------------------------------------------ ipconfig

    private void ipconfig(String line, CommandResult r) {
        String flags = line.substring("ipconfig".length()).trim().toLowerCase();
        SystemState.Adapter a = engine.adapter();
        if (flags.isEmpty()) {
            r.line("");
            r.line("Windows IP Configuration");
            r.line("");
            adapterBrief(a, r);
            r.summary = "ran ipconfig";
        } else if (flags.startsWith("/all")) {
            r.line("");
            r.line("Windows IP Configuration");
            r.line("");
            r.line("   Host Name . . . . . . . . . . . . : " + engine.state.hostname);
            r.line("   Primary Dns Suffix  . . . . . . . : corp.local");
            r.line("   Node Type . . . . . . . . . . . . : Hybrid");
            r.line("   IP Routing Enabled. . . . . . . . : No");
            r.line("   WINS Proxy Enabled. . . . . . . . : No");
            r.line("");
            r.line("Ethernet adapter " + a.name + ":");
            r.line("");
            r.line("   Connection-specific DNS Suffix  . : " + a.dnsSuffix);
            r.line("   Description . . . . . . . . . . . : " + a.description);
            r.line("   Physical Address. . . . . . . . . : " + a.macAddress);
            r.line("   DHCP Enabled. . . . . . . . . . . : " + (a.dhcpEnabled ? "Yes" : "No"));
            r.line("   Autoconfiguration Enabled . . . . : Yes");
            if (a.dhcpEnabled) {
                r.line("   DHCP Server . . . . . . . . . . . : 192.168.1.1");
            }
            if (engine.hasApipa()) {
                r.line("   Autoconfiguration IPv4 Address. . : " + a.ipAddress + " (Preferred)");
                r.line("   Subnet Mask . . . . . . . . . . . : " + a.subnetMask);
            } else if (!a.ipAddress.isEmpty()) {
                r.line("   IPv4 Address. . . . . . . . . . . : " + a.ipAddress + " (Preferred)");
                r.line("   Subnet Mask . . . . . . . . . . . : " + a.subnetMask);
                if (a.dhcpEnabled) {
                    r.line("   Lease Obtained. . . . . . . . . . : Monday, December 14, 2026 8:02:11 AM");
                    r.line("   Lease Expires . . . . . . . . . . : Tuesday, December 15, 2026 8:02:11 AM");
                }
            } else if (!a.linkUp) {
                r.line("   Media State . . . . . . . . . . . : Media disconnected");
            }
            r.line("   Default Gateway . . . . . . . . . : " + a.defaultGateway);
            r.line("   DNS Servers . . . . . . . . . . . : " + a.dnsServer);
            r.line("   NetBIOS over Tcpip. . . . . . . . : Enabled");
            r.summary = "ran ipconfig /all";
        } else if (flags.startsWith("/release")) {
            if (!a.dhcpEnabled) {
                r.line("The operation failed as no adapter is in the state permissible for this operation.");
            } else {
                a.ipAddress = "";
                a.subnetMask = "";
                a.defaultGateway = "";
                r.stateChanged = true;
                r.line("Ethernet adapter " + a.name + ":");
                r.line("");
                r.line("   Connection-specific DNS Suffix  . : " + a.dnsSuffix);
                r.line("   Default Gateway . . . . . . . . . :");
                r.summary = "released the DHCP lease";
            }
        } else if (flags.startsWith("/renew")) {
            if (!a.dhcpEnabled || !engine.isServiceRunning("dhcp")) {
                r.line("The operation failed as no adapter is in the state permissible for this operation.");
                r.summary = "tried ipconfig /renew but it failed";
            } else if (a.dhcpServerReachable) {
                a.ipAddress = a.dhcpPoolIp;
                a.subnetMask = "255.255.255.0";
                a.defaultGateway = "192.168.1.1";
                if (a.autoDns) {
                    a.dnsServer = "192.168.1.1";
                }
                r.stateChanged = true;
                r.line("Ethernet adapter " + a.name + ":");
                r.line("");
                r.line("   Connection-specific DNS Suffix  . : " + a.dnsSuffix);
                r.line("   IPv4 Address. . . . . . . . . . . : " + a.ipAddress);
                r.line("   Subnet Mask . . . . . . . . . . . : " + a.subnetMask);
                r.line("   Default Gateway . . . . . . . . . : " + a.defaultGateway);
                r.summary = "renewed the DHCP lease and obtained " + a.ipAddress;
            } else {
                a.ipAddress = a.apipaIp;
                a.subnetMask = "255.255.0.0";
                a.defaultGateway = "";
                a.dnsServer = "";
                r.stateChanged = true;
                adapterBrief(a, r);
                r.summary = "renew failed, Windows fell back to an APIPA address";
            }
        } else if (flags.startsWith("/flushdns")) {
            int n = engine.state.dnsCache.size() + engine.state.negativeDnsCache.size();
            engine.state.dnsCache.clear();
            engine.state.negativeDnsCache.clear();
            r.line("Successfully flushed the DNS Resolver Cache.");
            r.stateChanged = n > 0;
            r.summary = "flushed the DNS cache";
        } else {
            r.line("Usage: ipconfig [ /all | /release | /renew | /flushdns ]");
        }
    }

    private void adapterBrief(SystemState.Adapter a, CommandResult r) {
        r.line("Ethernet adapter " + a.name + ":");
        r.line("");
        r.line("   Connection-specific DNS Suffix  . : " + a.dnsSuffix);
        if (engine.hasApipa()) {
            r.line("   Autoconfiguration IPv4 Address. . : " + a.ipAddress + " (Preferred)");
            r.line("   Subnet Mask . . . . . . . . . . . : " + a.subnetMask);
        } else if (!a.ipAddress.isEmpty()) {
            r.line("   IPv4 Address. . . . . . . . . . . : " + a.ipAddress);
            r.line("   Subnet Mask . . . . . . . . . . . : " + a.subnetMask);
        } else if (!a.linkUp) {
            r.line("   Media State . . . . . . . . . . . : Media disconnected");
        }
        r.line("   Default Gateway . . . . . . . . . : " + a.defaultGateway);
    }

    // ------------------------------------------------------------------ ping / nslookup / tracert

    private void ping(String target, CommandResult r) {
        if (target.isEmpty()) {
            r.line("Usage: ping <hostname or IP>");
            return;
        }
        String t = target.split(" ")[0];
        String ip = engine.isIpLiteral(t) ? t : engine.resolveName(t);
        r.summary = "pinged " + t + (ip != null && engine.hostReachable(ip) ? " successfully" : " unsuccessfully");
        if (ip == null) {
            r.line("Ping request could not find host " + t + ". Please check the name and try again.");
            return;
        }
        boolean reachable = engine.hostReachable(ip);
        int base = 15 + Math.abs(t.hashCode() % 20);
        r.line("");
        r.line("Pinging " + t + " [" + ip + "] with 32 bytes of data:");
        for (int i = 0; i < 4; i++) {
            if (reachable) {
                r.line("Reply from " + ip + ": bytes=32 time=" + (base + i) + "ms TTL=115");
            } else {
                r.line("Request timed out.");
            }
        }
        r.line("");
        r.line("Ping statistics for " + ip + ":");
        r.line("    Packets: Sent = 4, Received = " + (reachable ? 4 : 0) + ", Lost = " + (reachable ? 0 : 4) + " (" + (reachable ? 0 : 100) + "% loss),");
        if (reachable) {
            r.line("Approximate round trip times in milli-seconds:");
            r.line("    Minimum = " + base + "ms, Maximum = " + (base + 3) + "ms, Average = " + (base + 1) + "ms");
        }
    }

    private void nslookup(String target, CommandResult r) {
        if (target.isEmpty()) {
            r.line("Usage: nslookup <hostname>");
            return;
        }
        String t = target.split(" ")[0];
        if (engine.dnsServerReachable()) {
            String server = engine.adapter().dnsServer.equals("8.8.8.8") ? "dns.google" : "router.corp.local";
            String ip = engine.resolveName(t);
            r.line("Server:  " + server);
            r.line("Address:  " + engine.adapter().dnsServer);
            r.line("");
            if (ip == null) {
                r.line("*** " + server + " can't find " + t + ": Non-existent domain");
            } else {
                r.line("Non-authoritative answer:");
                r.line("Name:    " + t);
                r.line("Address:  " + ip);
            }
            r.summary = "ran nslookup " + t;
        } else {
            r.line("Server:  UnKnown");
            r.line("Address:  " + (engine.adapter().dnsServer.isEmpty() ? "0.0.0.0" : engine.adapter().dnsServer));
            r.line("");
            r.line("DNS request timed out.");
            r.line("    timeout was 2 seconds.");
            r.line("*** UnKnown can't find " + t + ": " + (engine.gatewayReachable() ? "No response from server" : "Timed out"));
            r.summary = "nslookup " + t + " failed because DNS is unavailable";
        }
    }

    private void tracert(String target, CommandResult r) {
        if (target.isEmpty()) {
            r.line("Usage: tracert <hostname or IP>");
            return;
        }
        String t = target.split(" ")[0];
        String ip = engine.isIpLiteral(t) ? t : engine.resolveName(t);
        if (ip == null) {
            r.line("Unable to resolve target system name " + t + ".");
            r.summary = "tracert could not resolve " + t;
            return;
        }
        r.line("");
        r.line("Tracing route to " + t + " [" + ip + "] over a maximum of 30 hops:");
        r.line("");
        if (!engine.hasValidLanIp()) {
            r.line("  1     *        *        *     Request timed out.");
            r.line("  2     *        *        *     Request timed out.");
            r.summary = "tracert showed no usable route";
            return;
        }
        r.line("  1     1 ms     1 ms     1 ms  192.168.1.1");
        if (engine.gatewayReachable()) {
            if (ip.startsWith("192.168.1.")) {
                r.line("  2     1 ms     1 ms     2 ms  " + ip);
            } else {
                r.line("  2    11 ms    10 ms    12 ms  10.20.0.1");
                r.line("  3    18 ms    17 ms    19 ms  84.116.220.1");
                r.line("  4    21 ms    20 ms    22 ms  " + ip);
            }
            r.line("Trace complete.");
        } else {
            r.line("  2     *        *        *     Request timed out.");
            r.line("  3     *        *        *     Request timed out.");
        }
        r.summary = "ran tracert to " + t;
    }

    // ------------------------------------------------------------------ system info and processes

    private void systeminfo(CommandResult r) {
        SystemState s = engine.state;
        r.line("Host Name:                 " + s.hostname);
        r.line("OS Name:                   " + s.osName);
        r.line("OS Version:                " + s.osVersion);
        r.line("System Type:               x64-based PC");
        r.line("System Boot Time:          approximately " + (s.uptimeMinutes / 60) + " hours ago");
        r.line("Domain:                    CORP");
        r.line("Logon Server:              " + s.hostname);
        r.line("");
        r.line("Network Card(s):           1 NIC(s) Installed.");
        r.line("                           [01]: " + engine.adapter().description);
        r.line("                           Connection Name: " + engine.adapter().name);
        r.line("                           DHCP Enabled: " + (engine.adapter().dhcpEnabled ? "Yes" : "No"));
        r.line("                           IP address(es): " + (engine.adapter().ipAddress.isEmpty() ? "[n/a]" : engine.adapter().ipAddress));
        r.summary = "ran systeminfo";
    }

    private void tasklist(CommandResult r) {
        r.line("");
        r.line("Image Name                     PID Session Name        Session#    Mem Usage      CPU");
        r.line("========================= ======== ================ =========== ============ ========");
        for (SystemState.ProcessInfo p : engine.state.processes) {
            r.line(String.format("%-25s %8d %-16s %10s %10d K %7.1f%%", p.name, p.pid, "Services", "0", p.memMb * 1024, p.cpuPercent));
        }
        r.summary = "listed running processes";
    }

    private void taskkill(String line, CommandResult r) {
        String rest = line.substring("taskkill".length()).trim();
        boolean force = rest.toLowerCase().contains("/f");
        String[] tokens = rest.split(" +");
        String target = null;
        for (int i = 0; i < tokens.length; i++) {
            String tk = tokens[i].toLowerCase();
            if ((tk.equals("/im") || tk.equals("/pid")) && i + 1 < tokens.length) {
                target = tokens[i + 1];
            }
        }
        if (target == null) {
            r.line("ERROR: Invalid syntax. Usage: taskkill /F /IM <name> or taskkill /F /PID <pid>");
            r.summary = "used taskkill with invalid syntax";
            return;
        }
        SystemState.ProcessInfo found = null;
        for (SystemState.ProcessInfo p : engine.state.processes) {
            if (target.equalsIgnoreCase(p.name) || target.equals(String.valueOf(p.pid))) {
                found = p;
                break;
            }
        }
        if (found == null) {
            r.line("ERROR: The process " + target + " not found.");
            r.summary = "tried to kill a process that does not exist";
            return;
        }
        if (!found.killable) {
            r.line("ERROR: Access is denied.");
            r.summary = "tried to kill a protected process";
            return;
        }
        if (!force) {
            r.line("ERROR: The process with PID " + found.pid + " could not be terminated.");
            r.line("Reason: This process can only be terminated forcefully (with /F option).");
            r.summary = "tried taskkill without /F";
            return;
        }
        engine.state.processes.remove(found);
        r.stateChanged = true;
        r.line("SUCCESS: The process " + found.name + " with PID " + found.pid + " has been terminated.");
        r.summary = "killed the process " + found.name;
    }

    // ------------------------------------------------------------------ repair tools

    private void sfc(CommandResult r) {
        r.line("Beginning system scan.  This process will take some time.");
        r.line("");
        if (engine.state.systemFilesCorrupted) {
            engine.state.systemFilesCorrupted = false;
            r.stateChanged = true;
            r.line("Windows Resource Protection found corrupt files and successfully repaired them.");
            r.summary = "sfc repaired corrupted system files";
        } else {
            r.line("Windows Resource Protection did not find any integrity violations.");
            r.summary = "sfc found no integrity violations";
        }
    }

    private void dism(String line, CommandResult r) {
        String rest = line.toLowerCase();
        if (!rest.contains("/online") || !rest.contains("/restorehealth")) {
            r.line("Deployment Image Servicing and Management tool");
            r.line("Version: 10.0.22631.1");
            r.line("");
            r.line("Error: 50.");
            r.line("This lab only supports: DISM /Online /Cleanup-Image /RestoreHealth");
            r.summary = "used DISM with an unsupported flag combination";
            return;
        }
        r.line("Deployment Image Servicing and Management tool");
        r.line("Version: 10.0.22631.1");
        r.line("");
        r.line("[===                10.0%                          ]");
        r.line("[================== 62.5%                          ]");
        r.line("[=============================== 100.0%            ]");
        r.line("The restore operation completed successfully.");
        if (engine.state.componentStoreCorrupted) {
            engine.state.componentStoreCorrupted = false;
            r.stateChanged = true;
            r.line("The component store corruption was repaired.");
            r.summary = "DISM repaired the component store";
        } else {
            r.line("No component store corruption was detected.");
            r.summary = "DISM found a healthy component store";
        }
    }

    // ------------------------------------------------------------------ services

    private void netStartStop(String line, CommandResult r) {
        boolean start = line.toLowerCase().startsWith("net start");
        String svc = removeQuotes(line.substring(start ? 9 : 8).trim()).toLowerCase();
        SystemState.ServiceInfo s = engine.state.services.get(svc);
        if (s == null) {
            r.line("The service name is invalid.");
            r.line("");
            r.line("More help is available by typing NET HELPMSG 2185.");
            r.summary = "tried to control an unknown service";
            return;
        }
        if (start) {
            if (s.running) {
                r.line("The " + s.displayName + " service is already started.");
                r.line("");
                r.line("More help is available by typing NET HELPMSG 2182.");
                r.summary = "tried to start a service that is already running";
                return;
            }
            s.running = true;
            r.stateChanged = true;
            r.line("The " + s.displayName + " service is starting.");
            r.line("The " + s.displayName + " service was started successfully.");
            r.summary = "started the " + svc + " service";
        } else {
            if (!s.running) {
                r.line("The " + s.displayName + " service is not started.");
                r.summary = "tried to stop a service that is not running";
                return;
            }
            s.running = false;
            r.stateChanged = true;
            r.line("The " + s.displayName + " service was stopped successfully.");
            r.summary = "stopped the " + svc + " service";
        }
    }

    private void scQuery(String line, CommandResult r) {
        String svc = removeQuotes(line.substring(8).trim()).toLowerCase();
        SystemState.ServiceInfo s = engine.state.services.get(svc);
        if (s == null) {
            r.line("[SC] EnumQueryServicesStatus:OpenService FAILED 1060:");
            r.line("The specified service does not exist as an installed service.");
            r.summary = "queried a service that does not exist";
            return;
        }
        r.line("");
        r.line("SERVICE_NAME: " + s.name);
        r.line("        DISPLAY_NAME       : " + s.displayName);
        r.line("        TYPE               : 10  WIN32_OWN_PROCESS");
        r.line("        STATE              : " + (s.running ? "4  RUNNING" : "1  STOPPED"));
        r.line("                                (STOPPABLE, NOT_PAUSABLE, ACCEPTS_SHUTDOWN)");
        r.line("        WIN32_EXIT_CODE    : 0  (0x0)");
        r.summary = "queried the " + svc + " service: " + (s.running ? "RUNNING" : "STOPPED");
    }

    // ------------------------------------------------------------------ network configuration

    private void netsh(String line, CommandResult r) {
        String clean = removeQuotes(line).trim();
        String[] tok = clean.split(" +");
        if (tok.length >= 3 && tok[0].equals("netsh") && tok[1].equals("interface")) {
            SystemState.Adapter a = engine.adapter();
            if (clean.contains("show config") || clean.contains("show address")) {
                adapterBrief(a, r);
                r.line("   DNS Servers . . . . . . . . . . . : " + (a.dnsServer.isEmpty() ? "(none)" : a.dnsServer));
                r.summary = "showed the IP configuration";
                return;
            }
            if (clean.contains("show dns")) {
                r.line("   DNS Servers . . . . . . . . . . . : " + (a.dnsServer.isEmpty() ? "(none)" : a.dnsServer));
                r.summary = "showed the DNS configuration";
                return;
            }
            int verbIdx = -1;
            for (int i = 2; i < tok.length; i++) {
                if (tok[i].equals("set")) {
                    verbIdx = i;
                    break;
                }
            }
            if (verbIdx >= 0 && verbIdx + 3 < tok.length) {
                String what = tok[verbIdx + 1];
                String name = tok[verbIdx + 2];
                if (!name.equalsIgnoreCase(a.name)) {
                    r.line("The parameter is incorrect.");
                    r.summary = "used netsh on an unknown adapter name";
                    return;
                }
                String[] rest = new String[tok.length - (verbIdx + 3)];
                for (int i = 0; i < rest.length; i++) {
                    rest[i] = tok[verbIdx + 3 + i];
                }
                if (what.equals("address")) {
                    applyAddress(a, rest, r);
                    return;
                }
                if (what.equals("dns")) {
                    applyDns(a, rest, r);
                    return;
                }
            }
        }
        r.line("The parameter is incorrect.");
        r.line("Supported in this lab:");
        r.line("  netsh interface ip show config");
        r.line("  netsh interface ip set address Ethernet dhcp | static <ip> <mask> <gateway>");
        r.line("  netsh interface ip set dns Ethernet dhcp | static <dns>");
        r.summary = "used netsh with unsupported arguments";
    }

    private void applyAddress(SystemState.Adapter a, String[] rest, CommandResult r) {
        if (rest[0].equalsIgnoreCase("dhcp")) {
            a.dhcpEnabled = true;
            if (a.dhcpServerReachable && engine.isServiceRunning("dhcp")) {
                a.ipAddress = a.dhcpPoolIp;
                a.subnetMask = "255.255.255.0";
                a.defaultGateway = "192.168.1.1";
                if (a.autoDns) {
                    a.dnsServer = "192.168.1.1";
                }
            } else {
                a.ipAddress = a.apipaIp;
                a.subnetMask = "255.255.0.0";
                a.defaultGateway = "";
                a.dnsServer = "";
            }
        } else if (rest[0].equalsIgnoreCase("static") && rest.length >= 4) {
            a.dhcpEnabled = false;
            a.ipAddress = rest[1];
            a.subnetMask = rest[2];
            a.defaultGateway = rest[3];
        } else if (rest.length >= 3) {
            a.dhcpEnabled = false;
            a.ipAddress = rest[0];
            a.subnetMask = rest[1];
            a.defaultGateway = rest[2];
        } else {
            r.line("The parameter is incorrect.");
            r.summary = "used netsh set address with bad arguments";
            return;
        }
        r.stateChanged = true;
        r.line("Ok.");
        adapterBrief(a, r);
        r.summary = "set the address configuration to " + (a.dhcpEnabled ? "DHCP" : "static " + a.ipAddress);
    }

    private void applyDns(SystemState.Adapter a, String[] rest, CommandResult r) {
        if (rest[0].equalsIgnoreCase("dhcp")) {
            a.autoDns = true;
            a.dnsServer = a.dhcpServerReachable ? "192.168.1.1" : "";
        } else if (rest[0].equalsIgnoreCase("static") && rest.length >= 2) {
            a.autoDns = false;
            a.dnsServer = rest[1];
        } else if (rest.length >= 1) {
            a.autoDns = false;
            a.dnsServer = rest[0];
        } else {
            r.line("The parameter is incorrect.");
            r.summary = "used netsh set dns with bad arguments";
            return;
        }
        r.stateChanged = true;
        r.line("Ok.");
        r.summary = "set the DNS server to " + (a.dnsServer.isEmpty() ? "(none)" : a.dnsServer);
    }

    // ------------------------------------------------------------------ printers

    private void printer(String line, CommandResult r) {
        String[] tok = removeQuotes(line).split(" +");
        if (tok.length >= 2 && tok[1].equalsIgnoreCase("list")) {
            for (SystemState.PrinterInfo p : engine.state.printers.values()) {
                r.line(p.name + "  |  " + (p.online ? "Online" : "Offline - Use Printer Offline is enabled") + "  |  Queue: " + p.queueCount + " job(s)");
            }
            r.summary = "listed printers";
            return;
        }
        if (tok.length >= 3) {
            String action = tok[1].toLowerCase();
            StringBuilder sb = new StringBuilder();
            for (int i = 2; i < tok.length; i++) {
                if (i > 2) {
                    sb.append(' ');
                }
                sb.append(tok[i]);
            }
            String name = sb.toString();
            SystemState.PrinterInfo p = engine.state.printers.get(name);
            if (p == null) {
                for (SystemState.PrinterInfo q : engine.state.printers.values()) {
                    if (q.name.equalsIgnoreCase(name)) {
                        p = q;
                        break;
                    }
                }
            }
            if (p == null) {
                r.line("Printer not found: " + name);
                r.summary = "used the printer tool on an unknown printer";
                return;
            }
            if (action.equals("online")) {
                p.online = true;
                r.stateChanged = true;
                r.line("Printer " + p.name + " is now online.");
                r.summary = "brought the printer " + p.name + " online";
            } else if (action.equals("offline")) {
                p.online = false;
                r.stateChanged = true;
                r.line("Printer " + p.name + " is now offline.");
                r.summary = "set the printer " + p.name + " offline";
            } else if (action.equals("clearqueue")) {
                p.queueCount = 0;
                r.stateChanged = true;
                r.line("Print queue cleared for " + p.name + ".");
                r.summary = "cleared the print queue";
            } else {
                r.line("Usage: printer list | printer online|offline|clearqueue <name>");
            }
            return;
        }
        r.line("Usage: printer list | printer online|offline|clearqueue <name>");
        r.summary = "used the printer tool with bad arguments";
    }

    // ------------------------------------------------------------------ help and helpers

    private void help(CommandResult r) {
        r.line("Available lab commands:");
        r.line("  ipconfig [/all | /release | /renew | /flushdns]");
        r.line("  ping <host>            nslookup <host>            tracert <host>");
        r.line("  hostname  whoami  systeminfo");
        r.line("  tasklist               taskkill /F /IM <name> | /PID <pid>");
        r.line("  sfc /scannow           DISM /Online /Cleanup-Image /RestoreHealth");
        r.line("  net start|stop <service>          sc query <service>");
        r.line("  netsh interface ip show config");
        r.line("  netsh interface ip set address Ethernet dhcp | static <ip> <mask> <gw>");
        r.line("  netsh interface ip set dns Ethernet dhcp | static <dns>");
        r.line("  printer list | printer online|offline|clearqueue <name>");
        r.line("");
        r.line("Lab control:  hint | ticket | quit");
        r.summary = "asked for help";
    }

    private static String firstWord(String s) {
        int i = s.indexOf(' ');
        return i < 0 ? s : s.substring(0, i);
    }

    private static String arg(String s) {
        int i = s.indexOf(' ');
        return i < 0 ? "" : s.substring(i + 1).trim();
    }

    private static String removeQuotes(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c != '"') {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
