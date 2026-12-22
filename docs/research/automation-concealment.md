# Automation Concealment — Research Only

**Status:** RESEARCH ONLY — NOT IMPLEMENTED  
**Scope:** TypeFlow Android IME.

## Purpose

This document records automation concealment as a threat-model topic. It is not an implementation plan and does not provide instructions, algorithms, or code for disguising automated input or evading bot-detection systems.

## Threat-model questions

- Which input sources does an authorized target application distinguish?
- What disclosures does the target's published policy require?
- Can a detector incorrectly classify ordinary assistive input as abusive automation?
- What evidence and user-facing explanation are provided when an input session is flagged?

## Explicit exclusions

TypeFlow must not implement humanization, stealth, event-trust spoofing, detector bypass, or other concealment behavior. Browser-controlled properties such as Event.isTrusted are not made trustworthy by assigning values in page JavaScript.

## Safe research outputs

Research may document publicly described detection categories, consent and disclosure requirements, false-positive rates, and reproducible test observations in authorized environments. Do not include evasion recipes or operational concealment code.
