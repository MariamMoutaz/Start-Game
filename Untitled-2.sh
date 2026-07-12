#!/bin/bash

# 1. Function to validate integers
is_integer() {
    if [[ "$1" =~ ^-?[0-9]+$ ]]; then
        return 0
    else
        return 1
    fi
}

# Array for numbers
valid_numbers=()

# Process arguments
for arg in "$@"; do
    if is_integer "$arg"; then
        valid_numbers+=("$arg")
    else
        echo "Warning: '$arg' is not a valid integer."
    fi
done

# 2. Check for at least two integers
if [ ${#valid_numbers[@]} -lt 2 ]; then
    echo "Error: At least two valid integers are required."
    exit 1
fi

# 3 & 4. Directory and File Setup
dir_name="TM298_Work"
[ -d "$dir_name" ] && rm -rf "$dir_name"
mkdir "$dir_name"
touch "$dir_name/summary.txt"

# Calculations
total=${#valid_numbers[@]}
sum=0
max=${valid_numbers[0]}
pos=0
non_pos=0

for n in "${valid_numbers[@]}"; do
    sum=$((sum + n))
    [ "$n" -gt "$max" ] && max=$n
    if [ "$n" -gt 0 ]; then ((pos++)); else ((non_pos++)); fi
done

# Average with 2 decimal places
avg=$(echo "scale=2; $sum / $total" | bc -l)

# Save to file
{
    echo "Total number of integers: $total"
    echo "Sum of all integers: $sum"
    echo "Maximum integer: $max"
    echo "Number of positive integers: $pos"
    echo "Number of non-positive integers: $non_pos"
    echo "Average of the integers: $avg"
} > "$dir_name/summary.txt"

# 5. Display output
echo "--- summary.txt content ---"
cat "$dir_name/summary.txt"


