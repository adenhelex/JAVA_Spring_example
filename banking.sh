#!/bin/bash

# Banking Application Management Script

APP_NAME="Interview Banking Demo"
PORT=8080
JAR_FILE="target/interview-banking-demo-0.0.1-SNAPSHOT.jar"

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

function start() {
    echo -e "${YELLOW}Starting $APP_NAME...${NC}"
    
    # Check if port is already in use
    if lsof -Pi :$PORT -sTCP:LISTEN -t >/dev/null ; then
        echo -e "${RED}Error: Port $PORT is already in use${NC}"
        echo "Run './banking.sh stop' to stop the existing instance"
        exit 1
    fi
    
    # Start the application
    mvn spring-boot:run > app.log 2>&1 &
    echo $! > .app.pid
    
    echo -e "${GREEN}Application starting...${NC}"
    echo "PID: $(cat .app.pid)"
    echo "Logs: tail -f app.log"
    echo "Wait 10-15 seconds, then access: http://localhost:$PORT"
}

function stop() {
    echo -e "${YELLOW}Stopping $APP_NAME...${NC}"
    
    # Kill process on port
    if lsof -Pi :$PORT -sTCP:LISTEN -t >/dev/null ; then
        lsof -ti:$PORT | xargs kill -9 2>/dev/null
        echo -e "${GREEN}Application stopped${NC}"
    else
        echo -e "${YELLOW}No application running on port $PORT${NC}"
    fi
    
    # Clean up PID file
    rm -f .app.pid
}

function restart() {
    echo -e "${YELLOW}Restarting $APP_NAME...${NC}"
    stop
    sleep 2
    start
}

function status() {
    if lsof -Pi :$PORT -sTCP:LISTEN -t >/dev/null ; then
        PID=$(lsof -ti:$PORT)
        echo -e "${GREEN}✓ Application is running${NC}"
        echo "PID: $PID"
        echo "Port: $PORT"
        echo "URL: http://localhost:$PORT"
        echo "H2 Console: http://localhost:$PORT/h2-console"
    else
        echo -e "${RED}✗ Application is not running${NC}"
    fi
}

function build() {
    echo -e "${YELLOW}Building $APP_NAME...${NC}"
    mvn clean install
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}Build successful${NC}"
    else
        echo -e "${RED}Build failed${NC}"
        exit 1
    fi
}

function logs() {
    if [ -f "app.log" ]; then
        tail -f app.log
    else
        echo -e "${RED}No log file found${NC}"
        echo "Application may not be running or logs are in Maven output"
    fi
}

function test() {
    echo -e "${YELLOW}Running tests...${NC}"
    mvn test
}

function usage() {
    echo "Banking Application Manager"
    echo ""
    echo "Usage: $0 {start|stop|restart|status|build|logs|test}"
    echo ""
    echo "Commands:"
    echo "  start    - Start the application"
    echo "  stop     - Stop the application"
    echo "  restart  - Restart the application"
    echo "  status   - Check application status"
    echo "  build    - Build the application"
    echo "  logs     - Tail application logs"
    echo "  test     - Run tests"
    echo ""
}

# Main script
case "$1" in
    start)
        start
        ;;
    stop)
        stop
        ;;
    restart)
        restart
        ;;
    status)
        status
        ;;
    build)
        build
        ;;
    logs)
        logs
        ;;
    test)
        test
        ;;
    *)
        usage
        exit 1
        ;;
esac

