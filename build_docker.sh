#!/bin/bash
NAMESPACE="${1:-codebase_b1985_app}"
docker build -t "$NAMESPACE" .
