# Fresche Solutions App - Documentation Overview

This document is your starting point for reviewing the generated Fresche Solutions App application.

## Where to Start

The primary document for your review is **[ItemsForReview.md](reports/ItemsForReview.md)**.
It consolidates findings from all analysis reports and highlights items requiring attention
before the application meets acceptance criteria.

## Application Reports

The following reports provide analysis of the generated application:

- [BackendCompilationReport.md](reports/BackendCompilationReport.md)
- [BackendRuntimeReport.md](reports/BackendRuntimeReport.md)
- [BackendTestCompilationReport.md](reports/BackendTestCompilationReport.md)
- [FrontendCompilationReport.md](reports/FrontendCompilationReport.md)
- [FrontendRuntimeReport.md](reports/FrontendRuntimeReport.md)
- [ImplementationCheck.md](reports/ImplementationCheck.md)
- [ItemsForReview.md](reports/ItemsForReview.md)


> Each program directory under `programs/` also contains dedicated validation reports covering
> business rules verification and implementation plan validation.

## Complete File Structure

- [Readme](../readme.md)

- **api/**
  - [common-components.yaml](api/common-components.yaml)
- **files/**
  - [QUIZDSPF.dspf](files/QUIZDSPF.dspf)
  - [QUIZSCORE.pf](files/QUIZSCORE.pf)
- **metadata/**
  - **db/**
    - [dbfield-name-mappings.json](metadata/db/dbfield-name-mappings.json)
    - [dbkey-field-mappings.json](metadata/db/dbkey-field-mappings.json)
    - [dblf-to-pf-mappings.json](metadata/db/dblf-to-pf-mappings.json)
    - [processed-files-registry.json](metadata/db/processed-files-registry.json)
    - [unresolved-program-calls-registry.json](metadata/db/unresolved-program-calls-registry.json)
  - [6722e386-4637-47d6-b71b-cac6556d8091-metadata.json](metadata/6722e386-4637-47d6-b71b-cac6556d8091-metadata.json)
  - [code-structure.json](metadata/code-structure.json)
  - [frontendMenu.json](metadata/frontendMenu.json)
  - [serviceOperationEntries.json](metadata/serviceOperationEntries.json)
  - [used-names.json](metadata/used-names.json)
- **programs/**
  - **QUIZPGM/**
    - **api/**
      - [openapi.yaml](programs/QUIZPGM/api/openapi.yaml)
    - **metadata/**
      - [QUIZPGM Business Rules.md](programs/QUIZPGM/metadata/QUIZPGM%20Business%20Rules.md)
      - [QUIZPGM Call Hierarchy.json](programs/QUIZPGM/metadata/QUIZPGM%20Call%20Hierarchy.json)
      - [frontendRoutes.json](programs/QUIZPGM/metadata/frontendRoutes.json)
    - **plans/**
      - [gitFrontEndImpactedFilesQUIZPGM.json](programs/QUIZPGM/plans/gitFrontEndImpactedFilesQUIZPGM.json)
      - [planFrontendScreen_quiz-screen_QUIZPGM.md](programs/QUIZPGM/plans/planFrontendScreen_quiz-screen_QUIZPGM.md)
      - [planServiceLayerQUIZPGM.md](programs/QUIZPGM/plans/planServiceLayerQUIZPGM.md)
    - **program/**
      - [QUIZPGM.rpgle](programs/QUIZPGM/program/QUIZPGM.rpgle)
    - **reports/**
      - [business_rules_validation_QUIZPGM.md](programs/QUIZPGM/reports/business_rules_validation_QUIZPGM.md)
      - [validation_QUIZPGM_planFrontendScreen_quiz-screen_QUIZPGM.md](programs/QUIZPGM/reports/validation_QUIZPGM_planFrontendScreen_quiz-screen_QUIZPGM.md)
      - [validation_QUIZPGM_planServiceLayerQUIZPGM.md](programs/QUIZPGM/reports/validation_QUIZPGM_planServiceLayerQUIZPGM.md)
    - **screens/**
      - [QUIZPGM_Quiz_Screen.json](programs/QUIZPGM/screens/QUIZPGM_Quiz_Screen.json)
- **reports/**
  - [BackendCompilationReport.md](reports/BackendCompilationReport.md)
  - [BackendRuntimeReport.md](reports/BackendRuntimeReport.md)
  - [BackendTestCompilationReport.md](reports/BackendTestCompilationReport.md)
  - [FrontendCompilationReport.md](reports/FrontendCompilationReport.md)
  - [FrontendRuntimeReport.md](reports/FrontendRuntimeReport.md)
  - [ImplementationCheck.md](reports/ImplementationCheck.md)
  - [ItemsForReview.md](reports/ItemsForReview.md)

