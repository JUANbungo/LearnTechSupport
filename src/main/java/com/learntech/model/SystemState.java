package com.learntech.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The complete simulated state of the training workstation.
 * The simulation engine is the only component allowed to mutate this state.
 * Nothing in this application ever touches the real operating system.
 */
public class SystemState {

    public static class Adapter {
        public String name = "Ethernet";
        public String description = "Intel(R) Ethernet Connection I219-LM";
        public boolean linkUp = true;
        public boolean dhcpEnabled = true;
        public boolean dhcpServerReachable = true;
        public String ipAddress = "";
        public String subnetMask = "";
        public String defaultGateway = "";
        public String dnsServer = "";
        public boolean autoDns = true;
        public String dhcpPoolIp = "192.168.1.124";
        public String apipaIp = "169.254.31.7";
        public String macAddress = "A4-BB-6D-3E-91-0C";
        public String dnsSuffix = "corp.local";
    }

    public static class ProcessInfo {
        public String name;
        public int pid;
        public double cpuPercent;
        public int memMb;
        public String description;
        public boolean killable = true;

        public ProcessInfo(String name, int pid, double cpuPercent, int memMb, String description) {
            this.name = name;
            this.pid = pid;
            this.cpuPercent = cpuPercent;
            this.memMb = memMb;
            this.description = description;
        }
    }

    public static class ServiceInfo {
        public String name;
        public String displayName;
        public boolean running;
        public String startType = "Automatic";

        public ServiceInfo(String name, String displayName, boolean running, String startType) {
            this.name = name;
            this.displayName = displayName;
            this.running = running;
            this.startType = startType;
        }
    }

    public static class PrinterInfo {
        public String name;
        public boolean online = true;
        public int queueCount = 0;
        public String driver = "HP Universal Printing PCL 6";

        public PrinterInfo(String name, boolean online, int queueCount) {
            this.name = name;
            this.online = online;
            this.queueCount = queueCount;
        }
    }

    public Adapter adapter = new Adapter();
    public String hostname = "DESKTOP-104";
    public String loggedInUser = "dan.accounting";
    public String osName = "Microsoft Windows 11 Pro";
    public String osVersion = "10.0.22631 Build 22631";
    public long uptimeMinutes = 4255;

    public final Map<String, String> dnsCache = new LinkedHashMap<>();
    public final Set<String> negativeDnsCache = new LinkedHashSet<>();
    public final List<ProcessInfo> processes = new ArrayList<>();
    public final Map<String, ServiceInfo> services = new LinkedHashMap<>();
    public final Map<String, PrinterInfo> printers = new LinkedHashMap<>();

    public boolean systemFilesCorrupted = false;
    public boolean componentStoreCorrupted = false;

    /** A healthy baseline workstation; scenarios corrupt this state on top. */
    public static SystemState defaultWorkstation() {
        SystemState s = new SystemState();
        s.processes.add(new ProcessInfo("System Idle Process", 0, 0.0, 8, ""));
        s.processes.add(new ProcessInfo("System", 4, 0.3, 128, ""));
        s.processes.add(new ProcessInfo("explorer.exe", 2216, 1.2, 210, "Windows Explorer"));
        s.processes.add(new ProcessInfo("svchost.exe", 1108, 0.4, 96, "Host Process for Windows Services"));
        s.processes.add(new ProcessInfo("chrome.exe", 3904, 7.8, 812, "Google Chrome"));
        s.processes.add(new ProcessInfo("outlook.exe", 4112, 2.1, 356, "Microsoft Outlook"));
        s.processes.add(new ProcessInfo("teams.exe", 5120, 3.4, 540, "Microsoft Teams"));

        s.services.put("dhcp", new ServiceInfo("dhcp", "DHCP Client", true, "Automatic"));
        s.services.put("dnscache", new ServiceInfo("dnscache", "DNS Client", true, "Automatic"));
        s.services.put("spooler", new ServiceInfo("spooler", "Print Spooler", true, "Automatic"));
        s.services.put("wuauserv", new ServiceInfo("wuauserv", "Windows Update", true, "Manual"));
        s.services.put("bits", new ServiceInfo("bits", "Background Intelligent Transfer Service", true, "Manual"));
        s.services.put("lanmanserver", new ServiceInfo("lanmanserver", "Server", true, "Automatic"));

        s.printers.put("Office LaserJet 2F", new PrinterInfo("Office LaserJet 2F", true, 0));
        s.printers.put("Microsoft Print to PDF", new PrinterInfo("Microsoft Print to PDF", true, 0));
        return s;
    }
}
