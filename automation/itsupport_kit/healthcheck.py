"""Safe, read-only healthcheck of the machine the technician sits at.
Nothing is changed, installed or deleted: this only collects information."""

import platform
import shutil
import socket
import subprocess


def _run(cmd, timeout=10):
    try:
        result = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)
        return result.stdout.strip()
    except Exception as exc:
        return "unavailable (" + str(exc) + ")"


def check_disk():
    path = "C:/" if platform.system() == "Windows" else "/"
    try:
        total, used, free = shutil.disk_usage(path)
        pct = int(used * 100 / total)
        return ("Disk usage (" + path + ")", str(pct) + "% used, " + str(free // (1024 ** 3)) + " GB free", "OK" if pct < 85 else "WARN")
    except Exception as exc:
        return ("Disk usage", "unavailable: " + str(exc), "SKIP")


def check_memory():
    try:
        if platform.system() == "Windows":
            import ctypes

            class MemoryStatus(ctypes.Structure):
                _fields_ = [
                    ("dwLength", ctypes.c_ulong),
                    ("dwMemoryLoad", ctypes.c_ulong),
                    ("ullTotalPhys", ctypes.c_ulonglong),
                    ("ullAvailPhys", ctypes.c_ulonglong),
                    ("ullTotalPageFile", ctypes.c_ulonglong),
                    ("ullAvailPageFile", ctypes.c_ulonglong),
                    ("ullTotalVirtual", ctypes.c_ulonglong),
                    ("ullAvailVirtual", ctypes.c_ulonglong),
                    ("ullAvailExtendedVirtual", ctypes.c_ulonglong)
                ]

            stat = MemoryStatus()
            stat.dwLength = ctypes.sizeof(MemoryStatus)
            ctypes.windll.kernel32.GlobalMemoryStatusEx(ctypes.byref(stat))
            total_gb = stat.ullTotalPhys // (1024 ** 3)
            free_gb = stat.ullAvailPhys // (1024 ** 3)
            return ("Memory", str(stat.dwMemoryLoad) + "% in use (" + str(free_gb) + " of " + str(total_gb) + " GB free)", "OK" if stat.dwMemoryLoad < 90 else "WARN")
        fields = {}
        with open("/proc/meminfo", "r", encoding="utf-8") as handle:
            for line in handle:
                parts = line.split(":")
                if len(parts) == 2:
                    fields[parts[0].strip()] = parts[1].strip()
        total_kb = int(fields.get("MemTotal", "0").split()[0])
        avail_kb = int(fields.get("MemAvailable", "0").split()[0])
        load = int(100 * (total_kb - avail_kb) / total_kb) if total_kb else 0
        return ("Memory", str(load) + "% in use", "OK" if load < 90 else "WARN")
    except Exception as exc:
        return ("Memory", "unavailable: " + str(exc), "SKIP")


def check_dns():
    try:
        ip = socket.gethostbyname("www.microsoft.com")
        return ("DNS resolution", "www.microsoft.com resolved to " + ip, "OK")
    except Exception as exc:
        return ("DNS resolution", "failed: " + str(exc), "WARN")


def check_internet():
    flag = "-n" if platform.system() == "Windows" else "-c"
    out = _run(["ping", flag, "1", "8.8.8.8"])
    if out.startswith("unavailable"):
        return ("Internet reachability", out, "SKIP")
    lowered = out.lower()
    if "ttl=" in lowered or "1 received" in lowered:
        return ("Internet reachability", "ping to 8.8.8.8 succeeded", "OK")
    return ("Internet reachability", "ping to 8.8.8.8 failed", "WARN")


def check_ipconfig():
    if platform.system() == "Windows":
        out = _run(["ipconfig", "/all"])
        if out.startswith("unavailable"):
            return ("IP configuration", out, "SKIP")
        if "169.254." in out:
            return ("IP configuration", "APIPA address detected: no DHCP lease", "WARN")
        return ("IP configuration", "no APIPA address detected", "OK")
    if platform.system() == "Linux":
        return ("IP configuration", _run(["hostname", "-I"]), "OK")
    return ("IP configuration", "not checked on this platform", "SKIP")


def run():
    print("=================================================================")
    print(" IT SUPPORT KIT - SAFE READ-ONLY HEALTHCHECK")
    print(" Nothing is changed, installed or deleted.")
    print("=================================================================")
    for name, detail, status in [check_disk(), check_memory(), check_dns(), check_internet(), check_ipconfig()]:
        print(" [" + status + "] " + name + ": " + detail)
    print("=================================================================")
    print(" For any WARN item, open the matching knowledge base solution,")
    print(" for example: python -m itsupport_kit kb search no internet")
