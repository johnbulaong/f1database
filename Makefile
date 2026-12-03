JAR     = mssql-jdbc-13.4.0.jre11.jar
CP      = .;$(JAR) 		## CP      = .:$(JAR) for macOS 
SOURCES = F1CLI.java
CLASSES = F1CLI.class

# ──────────────────────────────────────────────
# Default: compile everything
# ──────────────────────────────────────────────
.PHONY: all compile run clean help

all: compile

## compile – Compile F1CLI.java
compile: $(CLASSES)

$(CLASSES): $(SOURCES)
	javac -cp "$(CP)" $(SOURCES)

## run – Launch the interactive F1 CLI
run: $(CLASSES)
	java -cp "$(CP)" F1CLI

## clean – Remove compiled .class files
clean:
	rm -f $(CLASSES)

## help – Show available targets
help:
	@echo ""
	@echo "Usage: make [target]"
	@echo ""
	@echo "Targets:"
	@echo "  all      (default) Compile the Java source files"
	@echo "  compile  Compile F1CLI.java"
	@echo "  run      Start the interactive CLI (runs F1CLI)"
	@echo "  clean    Delete compiled .class files"
	@echo "  help     Show this message"
	@echo ""
	@echo "Typical workflow:"
	@echo "  1. Create tables manually in VS Code (see README Step 1)"
	@echo "  2. make compile"
	@echo "  3. make run"
	@echo "  4. Use option P inside the CLI to populate from data.sql"
	@echo ""