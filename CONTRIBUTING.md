# Contributing to Optima Browser

Thank you for your interest in contributing! 🎉

## Code of Conduct

This project is open source. Please read our [Code of Conduct](./CODE_OF_CONDUCT.md) to understand the community expectations.

## Development Setup

### Prerequisites
- [.NET 8 SDK](https://dotnet.microsoft.com/download/dotnet/8.0)
- [Visual Studio 2022] (with WPF workload) or VS Code
- [WebView2 Runtime](https://developer.microsoft.com/en-us/microsoftedge/webview2/) (included on most modern Windows)

### Getting Started
1. **Fork the repository** and clone your fork locally
2. **Create a branch**: `git checkout -b feature/amazing-feature`
3. **Run the app**: `dotnet run` or `dotnet debug`
4. **Make your changes**
5. **Test your changes** thoroughly
6. **Commit with a descriptive message**: `git commit -m "feat: add amazing feature"`
7. **Push to your fork**: `git push origin feature/amazing-feature`
8. **Open a Pull Request**

## Project Structure

```
OptimaBrowser/
├── OptimaBrowser.csproj        # Project file with WebView2 package
├── App.xaml / App.xaml.cs      # Entry point, startup logic
├── MainWindow.xaml / MainWindow.xaml.cs # Main UI
├── Vault.cs                    # AES-256-GCM encrypted storage
├── Achievements.cs             # Achievement system
├── OptimaBrowser.cs            # Core browser logic
├── Pages/                      # UI pages (StartPage, Settings, etc.)
├── Assets/                     # Icons, images, theme files
├── README.md                   # Project documentation
└── docs/                       # Static site docs
```

## Coding Standards

- Follow the existing code style in the repository
- Use `///` XML comments for public APIs
- Keep methods small and focused (single responsibility principle)
- All encryption logic stays in `Vault.cs` - do not replicate it
- Theme system uses `ResourceDictionary` merged dictionaries
- Tests go in a `Tests/` folder or alongside source files as `*Tests.cs`

## Commit Message Convention

We use [Conventional Commits](https://www.conventionalcommits.org/):

```
<type>(<scope>): <subject>

<body>?

<footer>?
```

Types:
- `feat`: A new feature
- `fix`: A bug fix
- `docs`: Documentation only changes
- `style`: Formatting, missing semicolons, etc. (no code change)
- `refactor`: Code refactoring
- `test`: Adding missing tests
- `chore`: Maintenance tasks

Example: `feat(vault): add PBKDF2 key derivation with 200k iterations`

## Pull Request Process

1. Ensure your PR follows the [PR template](./.github/PULL_REQUEST_TEMPLATE.md)
2. All CI checks must pass (build, tests, CodeQL)
3. At least one maintainer must review and approve
4. Address any review feedback
5. Once approved, a maintainer will merge

## Issue Reporting

- Use the [issue template](./.github/ISSUE_TEMPLATE.md) if applicable
- Include reproduction steps and environment details
- Label issues appropriately (bug, feature, question, enhancement)