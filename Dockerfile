# Use Eclipse Temurin JDK as base image
FROM eclipse-temurin:21-jdk

# Install required packages for GUI applications
RUN apt-get update && \
    apt-get install -y \
    libx11-6 \
    libxext6 \
    libxrender1 \
    libxtst6 \
    libxi6 \
    && rm -rf /var/lib/apt/lists/*

# Set working directory
WORKDIR /app

# Copy the source code
COPY . .

# Set environment variables for X11 forwarding
ENV DISPLAY=:0

# Start with bash shell (container-as-dev-environment)
CMD ["/bin/bash"]