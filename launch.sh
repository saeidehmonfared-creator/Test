#!/bin/bash

SKIP_CREDENTIALS=false
LIBRARIES=""
BACKEND_PORT_OPTION=""
FRONTEND_PORT_OPTION=""

usage() {
    echo "Usage: ./launch.sh [-skipCredentials] [--libraries LIB1,LIB2] [--port BACKEND_PORT] [--frontend-port FRONTEND_PORT]"
    echo ""
    echo "  -skipCredentials      Start even when APP_IBMI_USERNAME or APP_IBMI_PASSWORD is not set."
    echo "  --libraries LIBS      Library list of the backend, comma-separated. Wins over APP_IBMI_LIBRARIES"
    echo "                        and over the list set at generation time."
    echo "  --port PORT           Port of the backend (default 8028). The frontend follows it."
    echo "  --frontend-port PORT  Port of the frontend (default 5173)."
}

while [ $# -gt 0 ]; do
    option="$1"
    value=""
    case "$option" in
        --libraries=*|--port=*|--frontend-port=*)
            value="${option#*=}"
            option="${option%%=*}"
            ;;
        --libraries|--port|--frontend-port)
            if [ $# -lt 2 ] || [[ "$2" == -* ]]; then
                echo "Missing value for $option"
                usage
                exit 1
            fi
            value="$2"
            shift
            ;;
    esac
    case "$option" in
        -skipCredentials)
            SKIP_CREDENTIALS=true
            ;;
        --libraries)
            LIBRARIES="${value// /}"
            if ! [[ "$LIBRARIES" =~ ^[A-Za-z0-9_\$#@.*]+(,[A-Za-z0-9_\$#@.*]+)*$ ]]; then
                echo "Invalid library list: $value (expected LIB1,LIB2)"
                exit 1
            fi
            ;;
        --port|--frontend-port)
            if ! [[ "$value" =~ ^[0-9]+$ ]] || [ "$value" -lt 1 ] || [ "$value" -gt 65535 ]; then
                echo "Invalid port for $option: $value"
                exit 1
            fi
            if [ "$option" = "--port" ]; then
                BACKEND_PORT_OPTION="$value"
            else
                FRONTEND_PORT_OPTION="$value"
            fi
            ;;
        -h|--help)
            usage
            exit 0
            ;;
        *)
            echo "Unknown option: $option"
            usage
            exit 1
            ;;
    esac
    shift
done

# Check for required environment variables
if [ -z "$APP_IBMI_USERNAME" ] || [ -z "$APP_IBMI_PASSWORD" ]; then
    if [ "$SKIP_CREDENTIALS" = true ]; then
        echo ""
        echo "=========================================="
        echo "⚠️  WARNING: Database credentials not set"
        echo "=========================================="
        echo "APP_IBMI_USERNAME or APP_IBMI_PASSWORD is not set (-skipCredentials)."
        echo "The application starts without default database credentials."
        echo "Users still sign in with their own IBM i user profile, and their requests"
        echo "use that profile's connection. Database access outside a signed-in request"
        echo "fails until the variables are set."
        echo "=========================================="
        echo ""
    else
        echo "ERROR: Required environment variables are not set."
        echo ""
        echo "The following environment variables must be set before running this application:"
        echo "  APP_IBMI_USERNAME - IBM i username for database authentication"
        echo "  APP_IBMI_PASSWORD - IBM i password for database authentication"
        echo "  APP_IBMI_HOST     - (Optional) IBM i hostname or IP address, defaults to configured value"
        echo "  APP_IBMI_LIBRARIES - (Optional) library list, comma-separated, defaults to the generated list"
        echo ""
        echo "These credentials are used to authenticate with the IBM i system and access"
        echo "the database. Please set these variables and try again."
        echo ""
        echo "To start the application without them, run: ./launch.sh -skipCredentials"

        exit 1
    fi
fi

SCRIPTS_DIR=$(pwd)
BACKEND_DIR="./backend"
chmod +x $BACKEND_DIR/mvnw
FRONTEND_DIR="./frontend"
BACKEND_PORT=${BACKEND_PORT_OPTION:-8028}
FRONTEND_PORT=${FRONTEND_PORT_OPTION:-5173}
FRONTEND_URL="http://localhost:$FRONTEND_PORT"


check_port_in_use() {
    local port=$1

    # Try different methods to check if port is in use
    if command -v lsof > /dev/null 2>&1; then
        # Unix/Linux/Mac with lsof
        lsof -i :$port > /dev/null 2>&1
        return $?
    elif command -v netstat > /dev/null 2>&1; then
        # Windows or systems with netstat
        netstat -an 2>/dev/null | grep -E "[:.]${port}\s" > /dev/null 2>&1
        return $?
    elif command -v ss > /dev/null 2>&1; then
        # Linux with ss (modern replacement for netstat)
        ss -ln | grep -E ":${port}\s" > /dev/null 2>&1
        return $?
    else
        # Fallback: try to connect to the port
        (echo > /dev/tcp/localhost/$port) > /dev/null 2>&1
        return $?
    fi
}

check_and_kill_port() {
    local port=$1
    local process_name=$2

    if check_port_in_use $port; then
        echo "Port $port is already in use for $process_name. Killing the process..."

        # Try different methods to kill the process using the port
        if command -v lsof > /dev/null 2>&1; then
            # Unix/Linux/Mac with lsof
            lsof -i :$port -t | xargs kill -9 2>/dev/null
        elif command -v netstat > /dev/null 2>&1; then
            # Windows with netstat - extract PID and kill it
            if [[ "$OSTYPE" == "cygwin" || "$OSTYPE" == "msys" || "$OSTYPE" == "win32" ]]; then
                # Windows-style kill
                netstat -ano | grep -E "[:.]${port}\s" | awk '{print $5}' | sort -u | xargs -r taskkill //PID //F 2>/dev/null
            else
                # Unix-style with netstat
                netstat -tulpn 2>/dev/null | grep -E ":${port}\s" | awk '{print $7}' | cut -d'/' -f1 | xargs -r kill -9 2>/dev/null
            fi
        fi

        sleep 2
        if check_port_in_use $port; then
            echo "Failed to kill process using port $port for $process_name. Please terminate it manually."
            return 1
        else
            echo "Successfully killed process using port $port."
            return 0
        fi
    else
        echo "Port $port is available."
        return 0
    fi
}

wait_for_service() {
    local service_name=$1
    local service_pid=$2
    local service_port=$3
    local max_attempts=${4:-60}
    local attempt=0

    echo "Waiting for $service_name to be ready..."
    while [ $attempt -lt $max_attempts ]; do
        # Check if process is still running
        if ! ps -p $service_pid > /dev/null 2>&1 && ! check_port_in_use $service_port; then
            echo "$service_name process stopped unexpectedly."
            return 1
        fi

        if check_port_in_use $service_port; then
            echo "$service_name is ready!"
            return 0
        fi

        if [ $((attempt % 5)) -eq 0 ]; then
            echo -n "."
        fi

        sleep 2
        ((attempt++))
    done

    echo ""
    echo "$service_name failed to start within expected time (${max_attempts} attempts)."
    return 1
}

cleanup() {
    local exit_code=${1:-0}
    echo "Stopping applications..."

    if [ ! -z "$FRONTEND_PID" ]; then
        kill -TERM $FRONTEND_PID 2>/dev/null || true
    fi

    if [ ! -z "$BACKEND_PID" ]; then
        kill -TERM $BACKEND_PID 2>/dev/null || true
    fi

    exit $exit_code
}

trap cleanup SIGINT SIGTERM

if [ ! -d "$BACKEND_DIR" ]; then
    echo "Backend folder doesn't exist."
    exit 1
fi

# Check and kill process using backend port if necessary
check_and_kill_port $BACKEND_PORT "Backend"
if [ $? -ne 0 ]; then
    echo "Could not free up backend port $BACKEND_PORT. Exiting."
    exit 1
fi

echo "Verifying backend build..."
cd "$BACKEND_DIR" || { echo "Cannot enter $BACKEND_DIR (check permissions)."; exit 1; }

# Try to compile tests
if [ -f "./mvnw" ]; then
    ./mvnw clean test-compile > /dev/null 2>&1
    TEST_COMPILE_STATUS=$?
else
    mvn clean test-compile > /dev/null 2>&1
    TEST_COMPILE_STATUS=$?
fi

# Determine if we need to skip tests
if [ $TEST_COMPILE_STATUS -ne 0 ]; then
    echo ""
    echo "=========================================="
    echo "⚠️  WARNING: Test Compilation Issues"
    echo "=========================================="
    echo "Backend tests have compilation errors."
    echo "Starting application with tests disabled."
    echo "=========================================="
    echo ""
    MAVEN_FLAGS="-Dmaven.test.skip=true"
else
    echo "✓ Backend build verification successful!"
    MAVEN_FLAGS=""
fi

# Launch options reach Spring as command-line arguments, which win over environment variables and application.yml.
SPRING_ARGS=""
if [ -n "$LIBRARIES" ]; then
    SPRING_ARGS="--application.library.default-list=$LIBRARIES"
fi
if [ -n "$BACKEND_PORT_OPTION" ]; then
    SPRING_ARGS="${SPRING_ARGS:+$SPRING_ARGS }--server.port=$BACKEND_PORT"
fi

echo "Starting backend..."
if [ -f "./mvnw" ]; then
    ./mvnw spring-boot:run $MAVEN_FLAGS ${SPRING_ARGS:+"-Dspring-boot.run.arguments=$SPRING_ARGS"} &
else
    mvn spring-boot:run $MAVEN_FLAGS ${SPRING_ARGS:+"-Dspring-boot.run.arguments=$SPRING_ARGS"} &
fi
BACKEND_PID=$!

# Wait for backend to be ready with health checks
if ! wait_for_service "backend" $BACKEND_PID $BACKEND_PORT 60; then
    echo "Failed to start backend. Stopping script."
    cleanup 1
fi

# Frontend startup — only when the frontend directory exists.
# When skipFrontendGeneration is enabled the skeleton does not include a
# frontend directory, so the script falls through to backend-only mode.
cd "$SCRIPTS_DIR"
if [ -d "$FRONTEND_DIR" ]; then
    # Check and kill process using frontend port if necessary
    check_and_kill_port $FRONTEND_PORT "Frontend"
    if [ $? -ne 0 ]; then
        echo ""
        echo "=========================================="
        echo "⚠️  WARNING: Frontend Port Conflict"
        echo "=========================================="
        echo "Port $FRONTEND_PORT is already in use and could not be freed."
        echo "The backend is running successfully on port $BACKEND_PORT."
        echo ""
        echo "To access the frontend, either:"
        echo "  1. Stop the process using port $FRONTEND_PORT and restart this script"
        echo "  2. Access the backend API directly at: http://localhost:$BACKEND_PORT"
        echo "=========================================="
        echo ""
        echo "Continuing in backend-only mode..."
        # Don't call cleanup - let backend keep running
        FRONTEND_PID=""
    else
            echo "Starting frontend..."
            cd "$FRONTEND_DIR"
    
            if [ ! -d "node_modules" ]; then
                if ! npm install --no-audit --no-fund --loglevel=error; then
                  echo ""
                  echo "==========================="
                  echo " ERROR: npm install failed"
                  echo "==========================="
                  echo " Please run 'npm install' manually in the frontend directory"
                  echo " to investigate what went wrong."
                  echo "==========================="
                  cleanup 1
                fi
                echo "npm install completed successfully."
            fi
    
            # A backend started on another port (--port) is reached through VITE_BACKEND_URL.
            if [ -n "$BACKEND_PORT_OPTION" ]; then
                export VITE_BACKEND_URL="http://localhost:$BACKEND_PORT"
            fi
            npm run dev -- --port "$FRONTEND_PORT" --strictPort &
            FRONTEND_PID=$!
    
            # Wait for frontend to be ready with health checks
            if ! wait_for_service "frontend" $FRONTEND_PID $FRONTEND_PORT 30; then
                echo "Failed to start frontend. Stopping script."
                cleanup 1
            fi
    
            echo "Opening browser..."
            if [[ "$OSTYPE" == "linux-gnu"* ]]; then
                xdg-open $FRONTEND_URL > /dev/null 2>&1 &
            elif [[ "$OSTYPE" == "darwin"* ]]; then
                open $FRONTEND_URL > /dev/null 2>&1 &
            elif [[ "$OSTYPE" == "cygwin" || "$OSTYPE" == "msys" || "$OSTYPE" == "win32" ]]; then
                start $FRONTEND_URL > /dev/null 2>&1 &
            else
                echo "Please manually open $FRONTEND_URL"
            fi
        fi
else
    echo ""
    echo "=========================================="
    echo "  No frontend directory found."
    echo "  Running in backend-only mode."
    echo "  Backend API: http://localhost:$BACKEND_PORT"
    echo "=========================================="
    echo ""
fi

if [ $TEST_COMPILE_STATUS -ne 0 ]; then
    echo ""
    echo "=========================================="
    echo "⚠️  REMINDER: Backend TEST Compilation Issues were found."
    echo "              Application started with tests disabled. "
    echo "=========================================="
    echo ""
fi
echo "Applications started. Press Ctrl+C to stop."

wait $BACKEND_PID ${FRONTEND_PID:+$FRONTEND_PID}
cleanup
