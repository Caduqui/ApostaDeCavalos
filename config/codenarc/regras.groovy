ruleset {
    ruleset("rulesets/basic.xml")
    ruleset("rulesets/imports.xml") {
        exclude "MisorderedStaticImports"
        exclude "NoWildcardImports"
    }
    ruleset("rulesets/unused.xml")
    ruleset("rulesets/braces.xml")
    TrailingWhitespace()
    NoTabCharacter()
    ConsecutiveBlankLines()
    FileEndsWithoutNewline()
    LineLength(length: 140)
    MethodSize(maxLines: 40)
    ClassSize(maxLines: 300)
    ParameterCount(maxParameters: 6)
}
