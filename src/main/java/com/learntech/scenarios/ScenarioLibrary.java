package com.learntech.scenarios;

import com.learntech.model.SystemState;

import java.util.List;

/**
 * The scenario database. MVP ships with 5 seeded scenarios; the same pattern
 * scales to the target of 100+ (40 L1, 40 L2, 20 enterprise).
 */
public final class ScenarioLibrary {

    private ScenarioLibrary() {
    }

    public static List<Scenario> all() {
        return List.of(new DhcpFailure(), new DnsFailure(), new StaticIpMisconfig(), new PrinterOffline(), new HighCpu());
    }

    // ------------------------------------------------------------- L1 network labs

    public static class DhcpFailure extends Scenario {
        public String id() { return "NET-101"; }
        public String title() { return "No internet in Accounting (DHCP failure)"; }
        public String level() { return "L1"; }
        public String category() { return "Network"; }
        public String complaint() {
            return "Hi, I am Dan from Accounting. Since this morning I cannot open any websites or reach the shared drives. Everything else on my computer seems fine. The computer was moved to a new desk over the weekend. My colleague at the next desk says her computer works.";
        }
        public void applyInitialState(SystemState s) {
            s.adapter.ipAddress = "169.254.31.7";
            s.adapter.subnetMask = "255.255.0.0";
            s.adapter.defaultGateway = "";
            s.adapter.dnsServer = "";
            s.dnsCache.put("fileserver01.corp.local", "192.168.1.10");
        }
        public boolean isResolved(SystemState s) {
            return s.adapter.ipAddress.startsWith("192.168.1.") && !s.adapter.defaultGateway.isEmpty() && !s.adapter.dnsServer.isEmpty();
        }
        public List<String> rootCauseKeywords() {
            return List.of("dhcp", "apipa", "169.254", "lease", "no valid ip", "ip address");
        }
        public List<String> hints() {
            return List.of(
                "Run ipconfig /all and look closely at the IPv4 address. Which special address range does it fall into?",
                "An address starting with 169.254 is an APIPA address: Windows could not get a lease from the DHCP server. The network card itself is connected.",
                "Ask the computer for a fresh lease: ipconfig /release, then ipconfig /renew. Verify with ping and nslookup before closing the ticket."
            );
        }
        public String solutionExplanation() {
            return "The workstation had lost its DHCP lease and fell back to an APIPA address (169.254.31.7). Forcing a release and renewal obtained a fresh lease, restoring the correct IP address, gateway and DNS settings.";
        }
        public String recommendedLesson() {
            return "TCP/IP basics: DHCP leases and APIPA (169.254.x.x)";
        }
    }

    public static class DnsFailure extends Scenario {
        public String id() { return "NET-102"; }
        public String title() { return "Websites will not open (DNS resolution failure)"; }
        public String level() { return "L1"; }
        public String category() { return "Network"; }
        public String complaint() {
            return "I cannot open any websites in my browser since yesterday, but other apps like Teams still connect fine. My internet is not completely dead, web pages just never load.";
        }
        public void applyInitialState(SystemState s) {
            s.adapter.ipAddress = "192.168.1.50";
            s.adapter.subnetMask = "255.255.255.0";
            s.adapter.defaultGateway = "192.168.1.1";
            s.adapter.dhcpEnabled = true;
            s.adapter.dhcpServerReachable = true;
            s.adapter.dnsServer = "192.168.1.99";
            s.adapter.autoDns = false;
        }
        public boolean isResolved(SystemState s) {
            return s.adapter.dnsServer.equals("192.168.1.1") || s.adapter.dnsServer.equals("8.8.8.8");
        }
        public List<String> rootCauseKeywords() {
            return List.of("dns", "name resolution", "nameserver", "resolver");
        }
        public List<String> hints() {
            return List.of(
                "Separate connectivity from name resolution: run ping 8.8.8.8 and ping www.google.com and compare the results.",
                "If pinging the IP works but the name fails, DNS is the suspect. Run nslookup www.google.com to see which server answers and whether it responds at all.",
                "The configured DNS server 192.168.1.99 is not responding. Fix it with netsh interface ip set dns Ethernet dhcp (or set the correct server 192.168.1.1), flush the cache and test again."
            );
        }
        public String solutionExplanation() {
            return "The workstation pointed at a dead DNS server (192.168.1.99). Restoring a working DNS server made name resolution work again; connectivity itself was never broken.";
        }
        public String recommendedLesson() {
            return "DNS troubleshooting: resolution path, nslookup and DNS client settings";
        }
    }

    public static class StaticIpMisconfig extends Scenario {
        public String id() { return "NET-103"; }
        public String title() { return "Contractor PC cannot reach anything (wrong static IP)"; }
        public String level() { return "L1"; }
        public String category() { return "Network"; }
        public String complaint() {
            return "An external contractor configured my PC with a fixed IP address yesterday. Since then nothing works: no internet, no shared folders. The cable and the wall port have been checked twice.";
        }
        public void applyInitialState(SystemState s) {
            s.adapter.dhcpEnabled = false;
            s.adapter.autoDns = false;
            s.adapter.ipAddress = "192.168.0.50";
            s.adapter.subnetMask = "255.255.255.0";
            s.adapter.defaultGateway = "192.168.0.1";
            s.adapter.dnsServer = "192.168.0.1";
        }
        public boolean isResolved(SystemState s) {
            return s.adapter.ipAddress.startsWith("192.168.1.") && !s.adapter.defaultGateway.isEmpty();
        }
        public List<String> rootCauseKeywords() {
            return List.of("static ip", "incorrect ip", "wrong subnet", "ip configuration", "192.168.0", "misconfigur");
        }
        public List<String> hints() {
            return List.of(
                "Compare the configured IP settings with the rest of the office. Other PCs and the gateway live in 192.168.1.x. Which subnet is this PC on?",
                "The PC is statically configured as 192.168.0.50/24 while the office network is 192.168.1.0/24, so it can never reach the real gateway at 192.168.1.1.",
                "Switch the adapter to DHCP with netsh interface ip set address Ethernet dhcp, or set a correct static address such as 192.168.1.60 255.255.255.0 192.168.1.1. Fix the DNS server too."
            );
        }
        public String solutionExplanation() {
            return "The workstation used a static configuration from the wrong subnet (192.168.0.x instead of 192.168.1.x). Correcting the address settings, or switching back to DHCP, restored connectivity.";
        }
        public String recommendedLesson() {
            return "IPv4 addressing and subnetting: why a wrong subnet breaks routing";
        }
    }

    // ------------------------------------------------------------- L2 labs

    public static class PrinterOffline extends Scenario {
        public String id() { return "PRN-201"; }
        public String title() { return "Shared printer shows Offline (spooler + queue)"; }
        public String level() { return "L2"; }
        public String category() { return "Printing"; }
        public String complaint() {
            return "The shared printer Office LaserJet 2F shows Offline and nothing I print comes out. I restarted my computer twice and checked the printer cable. Other people say the printer is working for them.";
        }
        public void applyInitialState(SystemState s) {
            s.services.get("spooler").running = false;
            SystemState.PrinterInfo p = s.printers.get("Office LaserJet 2F");
            p.online = false;
            p.queueCount = 7;
        }
        public boolean isResolved(SystemState s) {
            SystemState.PrinterInfo p = s.printers.get("Office LaserJet 2F");
            return s.services.get("spooler").running && p != null && p.online;
        }
        public List<String> rootCauseKeywords() {
            return List.of("spooler", "print spooler", "offline", "queue");
        }
        public List<String> hints() {
            return List.of(
                "The documents never leave the computer. Check whether the Windows service that manages printing is actually running: sc query spooler.",
                "The Print Spooler service is stopped. Start it with net start spooler, then look at the printer status itself.",
                "The printer is also flagged as Use Printer Offline. Bring it back with printer online Office LaserJet 2F and clear the stuck jobs with printer clearqueue Office LaserJet 2F."
            );
        }
        public String solutionExplanation() {
            return "Two faults stacked up: the Print Spooler service was stopped and the printer was flagged as Use Printer Offline with a stuck queue. Starting the spooler, bringing the printer online and clearing the queue fixed printing.";
        }
        public String recommendedLesson() {
            return "Windows printing architecture: spooler, printer status flags and queues";
        }
    }

    public static class HighCpu extends Scenario {
        public String id() { return "SYS-202"; }
        public String title() { return "Laptop is crawling (runaway process)"; }
        public String level() { return "L2"; }
        public String category() { return "System Performance"; }
        public String complaint() {
            return "My laptop is crawling. The fan is loud and everything takes ages to open. I did not install anything except a free PDF converter yesterday.";
        }
        public void applyInitialState(SystemState s) {
            s.processes.add(new SystemState.ProcessInfo("pdfsimplify_helper.exe", 7734, 91.5, 480, "PDFSimplify background helper"));
        }
        public boolean isResolved(SystemState s) {
            for (SystemState.ProcessInfo p : s.processes) {
                if (p.name.equalsIgnoreCase("pdfsimplify_helper.exe")) {
                    return false;
                }
            }
            return true;
        }
        public List<String> rootCauseKeywords() {
            return List.of("pdfsimplify", "task manager", "process", "high cpu", "cpu", "runaway");
        }
        public List<String> hints() {
            return List.of(
                "Something is consuming the CPU. Run tasklist and study the CPU column. Which process stands out from the rest?",
                "pdfsimplify_helper.exe is using about 91% CPU. That matches the free PDF converter installed yesterday.",
                "End the runaway process with taskkill /F /IM pdfsimplify_helper.exe, then confirm normal CPU usage with tasklist before writing the ticket."
            );
        }
        public String solutionExplanation() {
            return "A background helper installed by the free PDF converter was consuming over 90% CPU. Terminating the process restored performance; the converter itself should be uninstalled.";
        }
        public String recommendedLesson() {
            return "Process management: reading Task Manager output and safely ending processes";
        }
    }
}
