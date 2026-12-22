# Ethics and Responsible Use

TypeFlow is an Android input method for inserting text prepared by the user. It is intended for productivity, authorized testing, and accessibility-related workflows where permitted by the target application.

## Principles

- Respect the terms, policies, and rate limits of applications and websites.
- Do not use TypeFlow to impersonate human activity, evade bot detection, bypass access controls, or conceal automation.
- Keep Transparency Mode enabled by default and disclose automated input where practical.
- Do not enter passwords, authentication codes, or sensitive personal information into TypeFlow drafts.
- Stop testing when permission is absent or a target service requests that automation cease.
- Report suspected false positives with reproducible, non-sensitive evidence.

## Research boundary

Automation concealment is documented as a threat-model topic only. It is not an implemented TypeFlow feature. Detection diagnostics are passive and must not recommend evasion techniques.

## Limitations

Transparency logs are local Android diagnostics. They are not guaranteed to be visible to a target website or application. Any web disclosure event requires an explicit, authorized integration on the web application's side.
