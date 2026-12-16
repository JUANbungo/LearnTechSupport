// logscan - a fast, dependency-free log triage tool for IT support.
// Reads one or more log files, classifies every line by severity, groups
// repeated error patterns and prints a shift-ready summary.
//
// Build:  cmake -S cpp -B cpp/build && cmake --build cpp/build
// Usage:  logscan data/logs/sample_system.log [file2.log ...]

#include <algorithm>
#include <cctype>
#include <fstream>
#include <iostream>
#include <map>
#include <string>
#include <utility>
#include <vector>

struct FileStats {
    long total = 0;
    long critical = 0;
    long errorCount = 0;
    long warnings = 0;
    long info = 0;
    std::string firstStamp;
    std::string lastStamp;
    std::map<std::string, long> patterns;
};

static std::string toUpper(const std::string& text) {
    std::string out = text;
    for (std::size_t i = 0; i < out.size(); ++i) {
        out[i] = static_cast<char>(std::toupper(static_cast<unsigned char>(out[i])));
    }
    return out;
}

static std::string severityOf(const std::string& upper) {
    if (upper.find("CRITICAL") != std::string::npos || upper.find("FATAL") != std::string::npos) {
        return "CRITICAL";
    }
    if (upper.find("ERROR") != std::string::npos) {
        return "ERROR";
    }
    if (upper.find("WARN") != std::string::npos) {
        return "WARN";
    }
    return "INFO";
}

// Collapse variable parts (numbers) so repeated events group together:
// "attempt 3" and "attempt 4" become the same pattern.
static std::string normalize(const std::string& message) {
    std::string out = message;
    for (std::size_t i = 0; i < out.size(); ++i) {
        if (std::isdigit(static_cast<unsigned char>(out[i]))) {
            out[i] = '#';
        }
    }
    return out;
}

static void analyzeFile(const std::string& path, FileStats& stats) {
    std::ifstream file(path.c_str());
    if (!file.is_open()) {
        std::cout << "Cannot open file: " << path << std::endl;
        return;
    }
    std::string line;
    while (std::getline(file, line)) {
        if (line.empty()) {
            continue;
        }
        ++stats.total;
        std::string upper = toUpper(line);
        std::string severity = severityOf(upper);
        if (severity == "CRITICAL") { ++stats.critical; }
        else if (severity == "ERROR") { ++stats.errorCount; }
        else if (severity == "WARN") { ++stats.warnings; }
        else { ++stats.info; }

        std::size_t space = line.find(' ');
        std::string stamp = (space == std::string::npos) ? line : line.substr(0, space);
        if (stats.firstStamp.empty()) { stats.firstStamp = stamp; }
        stats.lastStamp = stamp;

        std::string message = (space == std::string::npos) ? line : line.substr(space + 1);
        ++stats.patterns[normalize(message)];
    }
}

static void printSummary(const std::string& path, const FileStats& stats) {
    std::cout << "=================================================================" << std::endl;
    std::cout << "LOG REPORT: " << path << std::endl;
    if (stats.total == 0) {
        std::cout << "No lines analyzed." << std::endl;
        return;
    }
    std::cout << "Window: " << stats.firstStamp << " to " << stats.lastStamp << std::endl;
    std::cout << "Lines: " << stats.total
              << "  | CRITICAL: " << stats.critical
              << "  | ERROR: " << stats.errorCount
              << "  | WARN: " << stats.warnings
              << "  | INFO: " << stats.info << std::endl;

    long problems = stats.critical + stats.errorCount;
    long rate = (problems * 100) / stats.total;
    std::cout << "Problem rate: " << rate << "%" << std::endl;

    std::vector<std::pair<std::string, long> > ranked;
    for (std::map<std::string, long>::const_iterator it = stats.patterns.begin(); it != stats.patterns.end(); ++it) {
        ranked.push_back(std::make_pair(it->first, it->second));
    }
    std::sort(ranked.begin(), ranked.end(),
        [](const std::pair<std::string, long>& a, const std::pair<std::string, long>& b) {
            return a.second > b.second;
        });

    std::cout << "Most frequent message patterns:" << std::endl;
    std::size_t shown = 0;
    for (std::vector<std::pair<std::string, long> >::const_iterator it = ranked.begin();
         it != ranked.end() && shown < 5; ++it, ++shown) {
        std::cout << "  " << it->second << "x  " << it->first.substr(0, 70) << std::endl;
    }

    if (stats.critical > 0) {
        std::cout << "Verdict: CRITICAL events found - triage this log now." << std::endl;
    } else if (rate > 20) {
        std::cout << "Verdict: elevated error rate - check the repeated patterns above." << std::endl;
    } else {
        std::cout << "Verdict: no critical events, error rate looks normal." << std::endl;
    }
}

int main(int argc, char** argv) {
    if (argc < 2) {
        std::cout << "Usage: logscan <logfile> [more.log ...]" << std::endl;
        std::cout << "Read-only: the tool never modifies the files it scans." << std::endl;
        return 1;
    }
    for (int i = 1; i < argc; ++i) {
        FileStats stats;
        analyzeFile(std::string(argv[i]), stats);
        printSummary(std::string(argv[i]), stats);
    }
    return 0;
}
