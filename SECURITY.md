# Security Policy

## Supported Versions

| Version | Supported          |
| ------- | ------------------ |
| 1.13.x  | ✅ Active support  |
| < 1.13  | ❌ No longer supported |

## Reporting a Vulnerability

If you discover a security vulnerability, **please do not open a public issue**. Instead, report it privately:

1. **Email**: security@denisvjr1.github.io (or create a private GitHub Security Advisory)
2. **GitHub Security Advisory**: Go to the "Security" tab → "Report a vulnerability"

Please include:
- A clear description of the vulnerability
- Steps to reproduce (if applicable)
- Potential impact assessment
- Any suggested fixes or mitigations

## Response Timeline

- **Initial response**: Within 72 hours
- **Assessment**: Within 7 days
- **Fix timeline**: Depends on severity (critical: days, high: 1-2 weeks, medium/low: next release)

## Security Features in Optima Browser

### Data Encryption (Optima Vault)
- **Algorithm**: AES-256-GCM (authenticated encryption)
- **Key derivation**: PBKDF2-SHA256 with 100,000 iterations
- **File format**: Magic header + salt (16B) + nonce (12B) + ciphertext + tag (16B)
- **Master password**: Never stored, only used for key derivation
- **Warning**: Forgotten password = unrecoverable data

### Network Security
- **Forced HTTPS**: HTTP → HTTPS upgrade (excludes localhost/private IPs)
- **TLS 1.3**: Handled natively by WebView2/Edge engine
- **Certificate validation**: Uses system trust store
- **No custom CA pinning**: Relies on OS/browser engine

### Ad/Tracker Blocking
- **Engine-level**: Network interception via WebView2
- **Lists**: 100+ known tracker/ad domains
- **Per-site exceptions**: Users can whitelist sites

### Privacy
- **No telemetry**: Disabled by default
- **No cloud sync**: All data local
- **No password manager**: Intentionally omitted (use dedicated password manager)
- **Session isolation**: Engine suspend on start page

## Security Best Practices for Contributors

### Dependencies
- All NuGet packages via Dependabot (weekly updates)
- `Microsoft.Web.WebView2` pinned to specific version
- Audit with `dotnet list package --vulnerable`

### Code Review Focus
- Any changes to `Vault.cs` require extra scrutiny
- Network request interception logic
- File I/O operations with user data
- Deserialization of untrusted data

### Build Pipeline Security
- CodeQL static analysis on every PR
- Dependency scanning via Dependabot
- Reproducible builds (single-file publish)
- Signed releases (future enhancement)

## Disclosure Policy

When a vulnerability is confirmed:
1. Private fix developed
2. Coordinated release with advisory
3. Public disclosure after fix is available
4. CVE requested if applicable

## Hall of Fame

Security researchers who responsibly disclosed issues:
- *(none yet — be the first!)*

---

**Remember**: Optima Browser is designed for privacy-conscious users. Security is a core feature, not an afterthought.