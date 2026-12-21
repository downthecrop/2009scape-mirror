#!/usr/bin/env python3
"""Compare two text files by extracting only numerals (0-9) and checking if they match."""

import sys


def extract_numerals(filepath):
    with open(filepath, "r") as f:
        text = f.read()
    return "".join(c for c in text if c in "0123456789")


def main():
    if len(sys.argv) != 3:
        print(f"Usage: {sys.argv[0]} <file1> <file2>")
        sys.exit(1)

    file1, file2 = sys.argv[1], sys.argv[2]

    nums1 = extract_numerals(file1)
    nums2 = extract_numerals(file2)

    print(f"Numerals from {file1}: {nums1}")
    print(f"Numerals from {file2}: {nums2}")
    print()

    if nums1 == nums2:
        print("MATCH — the numerals are identical.")
    else:
        print("NO MATCH — the numerals differ.")


if __name__ == "__main__":
    main()
