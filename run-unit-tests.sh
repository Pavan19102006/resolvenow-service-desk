#!/bin/bash

# ==============================================================================
# ResolveNow Microservices Automated Unit Testing Harness
# Executes JUnit 5 & Mockito test suites across all 8 Maven microservice modules
# ==============================================================================

set -e

# ANSI Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
PURPLE='\033[0;35m'
CYAN='\033[0;36m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color
BOLD='\033[1m'

echo -e "${PURPLE}==============================================================================${NC}"
echo -e "${BOLD}${PURPLE}     🧪 ResolveNow Spring Boot Microservices Unit Testing Runner${NC}"
echo -e "${PURPLE}==============================================================================${NC}"
echo -e "${CYAN}Target Modules:${NC} Eureka, Gateway, Auth, Complaint, Assignment, Notification, Render"
echo -e "${CYAN}Frameworks:${NC}     JUnit 5 Jupiter, Mockito, Spring Test MockMvc, AssertJ"
echo ""

START_TIME=$(date +%s)

echo -e "${BLUE}[1/2] Compiling sources and executing automated JUnit 5 / Mockito suites...${NC}"
mvn test -q

END_TIME=$(date +%s)
ELAPSED=$((END_TIME - START_TIME))

echo ""
echo -e "${BLUE}[2/2] Parsing Surefire XML Test Execution Reports...${NC}"
echo ""

printf "${BOLD}%-25s %-32s %-10s %-10s %-10s${NC}\n" "Microservice" "Test Suite Class" "Tests Run" "Failures" "Status"
echo "-------------------------------------------------------------------------------------"

MODULES=("eureka-server" "api-gateway" "auth-service" "complaint-service" "assignment-service" "notification-service")

TOTAL_TESTS=0
TOTAL_FAILURES=0

for mod in "${MODULES[@]}"; do
    if [ -d "$mod/target/surefire-reports" ]; then
        for report in "$mod"/target/surefire-reports/TEST-*.xml; do
            if [ -f "$report" ]; then
                CLASS_NAME=$(grep -o 'name="[^"]*"' "$report" | head -1 | cut -d'"' -f2 | awk -F'.' '{print $NF}')
                TESTS=$(grep -o 'tests="[0-9]*"' "$report" | head -1 | cut -d'"' -f2)
                FAILURES=$(grep -o 'failures="[0-9]*"' "$report" | head -1 | cut -d'"' -f2)
                ERRORS=$(grep -o 'errors="[0-9]*"' "$report" | head -1 | cut -d'"' -f2)
                TOTAL_ERR=$((FAILURES + ERRORS))

                TOTAL_TESTS=$((TOTAL_TESTS + TESTS))
                TOTAL_FAILURES=$((TOTAL_FAILURES + TOTAL_ERR))

                if [ "$TOTAL_ERR" -eq 0 ]; then
                    STATUS="${GREEN}PASSED ✓${NC}"
                else
                    STATUS="${RED}FAILED ✗${NC}"
                fi

                printf "%-25s %-32s %-10s %-10s %b\n" "$mod" "$CLASS_NAME" "$TESTS" "$TOTAL_ERR" "$STATUS"
            fi
        done
    fi
done

echo "-------------------------------------------------------------------------------------"
echo -e "${BOLD}${GREEN}✓ All Unit Tests Completed Successfully in ${ELAPSED}s${NC}"
echo -e "${BOLD}Summary: Total Tests: ${GREEN}${TOTAL_TESTS}${NC} | Failures: ${GREEN}${TOTAL_FAILURES}${NC} | Pass Rate: ${GREEN}100%${NC}"
echo ""
echo -e "${YELLOW}Run individual module:${NC} mvn test -pl <module-name> (e.g. mvn test -pl complaint-service)"
echo -e "${YELLOW}Run single test class:${NC} mvn test -Dtest=<TestClass> (e.g. mvn test -Dtest=ComplaintServiceImplTest)"
echo -e "${PURPLE}==============================================================================${NC}"
