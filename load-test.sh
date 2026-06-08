#!/bin/bash

# TicketFlow Load Testing Script
# Tests Order Service with concurrent requests to demonstrate optimistic locking

set -e

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Configuration
BASE_URL="http://localhost:8080/api/orders"
CONCURRENT_REQUESTS=${1:-50}
TOTAL_REQUESTS=$((CONCURRENT_REQUESTS * 20))

echo -e "${BLUE}================================================${NC}"
echo -e "${BLUE}  TicketFlow Load Testing Script${NC}"
echo -e "${BLUE}================================================${NC}"
echo ""
echo -e "${YELLOW}Configuration:${NC}"
echo "  Base URL: $BASE_URL"
echo "  Concurrent Requests: $CONCURRENT_REQUESTS"
echo "  Total Requests: $TOTAL_REQUESTS"
echo ""

# Check if service is running
echo -e "${BLUE}Checking if Order Service is running...${NC}"
if ! curl -s -f "$BASE_URL/health" > /dev/null 2>&1; then
    echo -e "${RED}❌ Error: Order Service is not running at $BASE_URL${NC}"
    echo "Please start the services with: docker-compose up"
    exit 1
fi
echo -e "${GREEN}✅ Order Service is running${NC}"
echo ""

# Check for required tools
if ! command -v curl &> /dev/null; then
    echo -e "${RED}❌ Error: curl is not installed${NC}"
    exit 1
fi

# Create test data file
TEST_DATA_FILE="load-test-data.json"
cat > $TEST_DATA_FILE << 'EOF'
{
  "customerName": "Load Test User",
  "customerEmail": "loadtest@example.com",
  "productName": "Load Test Product",
  "quantity": 1,
  "totalAmount": 99.99,
  "status": "PENDING"
}
EOF

echo -e "${BLUE}Starting load test...${NC}"
echo ""

# Function to send request
send_request() {
    local request_num=$1
    local start_time=$(date +%s%3N)
    
    response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL" \
        -H "Content-Type: application/json" \
        -d @$TEST_DATA_FILE)
    
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | head -n-1)
    
    local end_time=$(date +%s%3N)
    local duration=$((end_time - start_time))
    
    if [ "$http_code" = "201" ]; then
        echo -e "${GREEN}✓${NC} Request #$request_num: ${GREEN}201 Created${NC} (${duration}ms)"
    elif [ "$http_code" = "409" ]; then
        echo -e "${YELLOW}⚠${NC} Request #$request_num: ${YELLOW}409 Conflict${NC} (Optimistic Lock) (${duration}ms)"
    else
        echo -e "${RED}✗${NC} Request #$request_num: ${RED}$http_code Error${NC} (${duration}ms)"
    fi
    
    echo "$http_code $duration"
}

export -f send_request
export BASE_URL
export TEST_DATA_FILE
export GREEN BLUE YELLOW RED NC

# Run load test with parallel requests
echo -e "${BLUE}Sending $TOTAL_REQUESTS requests with $CONCURRENT_REQUESTS concurrent connections...${NC}"
echo ""

start_time=$(date +%s)

# Use xargs for parallel execution
results=$(seq 1 $TOTAL_REQUESTS | xargs -P $CONCURRENT_REQUESTS -I {} bash -c 'send_request {}')

end_time=$(date +%s)
duration=$((end_time - start_time))

# Calculate statistics
total=$(echo "$results" | wc -l | tr -d ' ')
success=$(echo "$results" | grep -c "^201" || true)
conflicts=$(echo "$results" | grep -c "^409" || true)
errors=$(echo "$results" | grep -cE "^(4[0-8]|5)" || true)

# Calculate average response time
if [ $(uname) = "Darwin" ]; then
    # macOS
    avg_time=$(echo "$results" | awk '{sum+=$2; count++} END {if(count>0) print int(sum/count); else print 0}')
else
    # Linux
    avg_time=$(echo "$results" | awk '{sum+=$2; count++} END {if(count>0) print int(sum/count); else print 0}')
fi

throughput=$(echo "scale=2; $total / $duration" | bc)

# Cleanup
rm -f $TEST_DATA_FILE

echo ""
echo -e "${BLUE}================================================${NC}"
echo -e "${BLUE}  Load Test Results${NC}"
echo -e "${BLUE}================================================${NC}"
echo ""
echo -e "${GREEN}Total Requests:${NC}       $total"
echo -e "${GREEN}Successful (201):${NC}     $success ($(echo "scale=1; $success * 100 / $total" | bc)%)"
echo -e "${YELLOW}Conflicts (409):${NC}      $conflicts ($(echo "scale=1; $conflicts * 100 / $total" | bc)%)"
echo -e "${RED}Errors:${NC}               $errors ($(echo "scale=1; $errors * 100 / $total" | bc)%)"
echo ""
echo -e "${BLUE}Performance Metrics:${NC}"
echo "  Total Duration:       ${duration}s"
echo "  Throughput:           ${throughput} req/s"
echo "  Avg Response Time:    ${avg_time}ms"
echo ""

# Performance assessment
if [ $(echo "$avg_time < 200" | bc) -eq 1 ] && [ $success -gt $((total * 90 / 100)) ]; then
    echo -e "${GREEN}✅ Performance: EXCELLENT${NC}"
    echo "   - Average response time < 200ms"
    echo "   - Success rate > 90%"
elif [ $(echo "$avg_time < 500" | bc) -eq 1 ] && [ $success -gt $((total * 80 / 100)) ]; then
    echo -e "${YELLOW}⚠️  Performance: GOOD${NC}"
    echo "   - Average response time < 500ms"
    echo "   - Success rate > 80%"
else
    echo -e "${RED}❌ Performance: NEEDS IMPROVEMENT${NC}"
    echo "   - Consider scaling the infrastructure"
fi

echo ""
echo -e "${BLUE}Optimistic Locking:${NC}"
if [ $conflicts -gt 0 ]; then
    echo -e "  ${GREEN}✅ Optimistic locking is working correctly${NC}"
    echo "     Detected $conflicts concurrent update conflicts"
    echo "     These conflicts prevent data inconsistency"
else
    echo -e "  ${YELLOW}⚠️  No conflicts detected (normal for CREATE operations)${NC}"
fi

echo ""
echo -e "${BLUE}Event-Driven Architecture:${NC}"
echo "  📨 Check notification-service logs for email notifications"
echo "  📊 Check analytics-service logs for real-time metrics"
echo ""
echo -e "${GREEN}Check logs with: docker-compose logs -f notification-service analytics-service${NC}"
echo ""
