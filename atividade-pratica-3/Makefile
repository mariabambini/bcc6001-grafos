JAVAC := javac
JAVA := java
OUT := out
DATA_DIR := data
OUTPUT_DIR := data/output
SOURCES := $(wildcard src/*.java src/utils/*.java)

ARGS := $(filter-out run,$(MAKECMDGOALS))
INPUT := $(if $(firstword $(ARGS)),$(DATA_DIR)/$(firstword $(ARGS)),$(DATA_DIR)/candidatos-vagas.txt)

.PHONY: compile run clean

compile:
	@mkdir -p $(OUT)
	@$(JAVAC) -d $(OUT) $(SOURCES)

# Executa a alocação de candidatos com Ford-Fulkerson (padrão: candidatos-vagas.txt)
run: compile
	@mkdir -p $(OUTPUT_DIR)
	@$(JAVA) -cp $(OUT) AlocacaoCandidatos $(INPUT) $(OUTPUT_DIR)/saida.txt

clean:
	@rm -rf $(OUT)

%:
	@:
