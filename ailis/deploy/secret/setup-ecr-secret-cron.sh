#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
SCRIPT_PATH="${SCRIPT_DIR}/create-ecr-secret.sh"
LOG_PATH="${SCRIPT_DIR}/create-ecr-secret.log"

CRON_JOB="0 */4 * * * ${SCRIPT_PATH} >> ${LOG_PATH} 2>&1"

# Remove existing cron job if present
crontab -l 2>/dev/null | grep -v "create-ecr-secret.sh" | crontab -

# Add new cron job
(crontab -l 2>/dev/null; echo "${CRON_JOB}") | crontab -

echo "Crontab registered successfully:"
crontab -l | grep "create-ecr-secret.sh"
