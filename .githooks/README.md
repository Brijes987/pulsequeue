# Git Hooks

## Installation

To install the pre-commit hook that prevents committing secrets:

```bash
cp .githooks/pre-commit .git/hooks/pre-commit
chmod +x .git/hooks/pre-commit
```

## Pre-commit Hook

The pre-commit hook checks for:
- `.env` file being committed
- Hardcoded passwords
- API keys
- AWS credentials
- Private keys

If secrets are detected, the commit will be blocked.

## Bypassing the Hook

If you need to bypass the hook (not recommended):

```bash
git commit --no-verify
```

## Manual Secret Scanning

You can manually run the secret check:

```bash
./.githooks/pre-commit
```
