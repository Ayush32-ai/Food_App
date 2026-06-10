# Contributing to FoodieAI

First off, thank you for considering contributing to FoodieAI! 🎉

## 🤝 Code of Conduct

By participating in this project, you agree to abide by our Code of Conduct:
- Be respectful and inclusive
- Accept constructive criticism gracefully
- Focus on what's best for the community
- Show empathy towards other community members

## 🐛 Found a Bug?

1. **Check if it's already reported**: Search existing issues
2. **Create a detailed bug report**:
   - Clear title and description
   - Steps to reproduce
   - Expected vs actual behavior
   - Screenshots if applicable
   - Device/OS information
   - App version

## 💡 Have a Feature Idea?

1. **Check if it's already requested**: Search existing issues
2. **Open a feature request**:
   - Describe the problem it solves
   - Explain your proposed solution
   - List alternatives you've considered
   - Add mockups/examples if possible

## 🔧 Development Setup

1. **Fork the repository**
```bash
git clone https://github.com/YOUR-USERNAME/foodieai.git
cd foodieai
```

2. **Create a branch**
```bash
git checkout -b feature/amazing-feature
```

3. **Make your changes**
- Write clean, readable code
- Follow Kotlin coding conventions
- Add comments for complex logic
- Update documentation if needed

4. **Test thoroughly**
- Run existing tests
- Add new tests for your feature
- Test on multiple devices/screen sizes
- Check for memory leaks

5. **Commit your changes**
```bash
git add .
git commit -m "feat: add amazing feature"
```

## 📝 Commit Message Guidelines

Follow [Conventional Commits](https://www.conventionalcommits.org/):

```
type(scope): subject

body (optional)

footer (optional)
```

**Types:**
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style changes (formatting, etc.)
- `refactor`: Code refactoring
- `perf`: Performance improvements
- `test`: Adding/updating tests
- `chore`: Maintenance tasks

**Examples:**
```
feat(search): add voice search functionality
fix(home): resolve crash when loading empty restaurants
docs(readme): update installation instructions
refactor(repository): simplify error handling logic
```

## 🎨 Code Style

### Kotlin Style Guide
- Follow official [Kotlin Style Guide](https://kotlinlang.org/docs/coding-conventions.html)
- Use meaningful variable names
- Keep functions small and focused
- Prefer immutability (`val` over `var`)
- Use data classes for models
- Leverage Kotlin's null safety

### Compose Best Practices
- Keep composables small and reusable
- Use `remember` for state
- Use `LaunchedEffect` for side effects
- Lift state when needed
- Use `derivedStateOf` for computed values

### Architecture Guidelines
- Follow Clean Architecture principles
- Separate concerns (UI, Domain, Data)
- Use dependency injection (Hilt)
- Repository pattern for data access
- ViewModels for business logic

## 🧪 Testing

### Unit Tests
```bash
./gradlew test
```

### UI Tests
```bash
./gradlew connectedAndroidTest
```

### Test Coverage
- Aim for >80% coverage
- Test edge cases
- Mock external dependencies
- Use JUnit 4/5 for unit tests
- Use Espresso for UI tests

## 📚 Documentation

- Update README.md if adding features
- Add KDoc comments for public APIs
- Update API documentation if needed
- Include examples in docs
- Keep documentation in sync with code

## 🔍 Pull Request Process

1. **Update your branch**
```bash
git fetch origin
git rebase origin/main
```

2. **Run tests and lint**
```bash
./gradlew test
./gradlew lint
```

3. **Push to your fork**
```bash
git push origin feature/amazing-feature
```

4. **Create Pull Request**
   - Use a clear title
   - Describe what and why
   - Link related issues
   - Add screenshots for UI changes
   - Request reviews

5. **Address review feedback**
   - Make requested changes
   - Push updates
   - Re-request review

6. **Merge**
   - Maintainer will merge after approval
   - Delete your branch after merge

## 🏆 Recognition

Contributors will be:
- Listed in CONTRIBUTORS.md
- Credited in release notes
- Given GitHub contributor badge

## 📋 Checklist

Before submitting a PR, ensure:

- [ ] Code follows project style guide
- [ ] All tests pass
- [ ] New tests added for new features
- [ ] Documentation updated
- [ ] Commit messages follow conventions
- [ ] No merge conflicts
- [ ] Code reviewed by yourself first
- [ ] Screenshots added for UI changes

## 🎯 Areas We Need Help

### High Priority
- [ ] Unit test coverage
- [ ] UI test automation
- [ ] Performance optimization
- [ ] Accessibility improvements
- [ ] Internationalization (i18n)

### Features
- [ ] User authentication
- [ ] Payment integration
- [ ] Order tracking
- [ ] Push notifications
- [ ] Offline mode
- [ ] Dark mode enhancements

### Backend
- [ ] API implementation
- [ ] Database schema
- [ ] ML models for recommendations
- [ ] Crowd prediction algorithm

### Documentation
- [ ] Video tutorials
- [ ] Architecture diagrams
- [ ] API examples
- [ ] Troubleshooting guide

## 💬 Communication

- **GitHub Issues**: Bug reports, feature requests
- **GitHub Discussions**: General questions, ideas
- **Email**: dev@foodieai.com
- **Slack**: foodieai-community (invite only)

## 📄 License

By contributing, you agree that your contributions will be licensed under the MIT License.

## 🙏 Thank You!

Your contributions make FoodieAI better for everyone. We appreciate your time and effort! ❤️

---

**Happy Coding! 🚀**
