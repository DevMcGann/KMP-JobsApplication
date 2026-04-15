import Shared
import SwiftUI

private final class JobFormCoordinator: ObservableObject {
    let viewModel: JobFormViewModel
    @Published var uiState: JobFormUiState
    private var cancellable: Shared.Cancellable?

    init() {
        let helper = ViewModelHelper()
        let vm = helper.getJobFormViewModel()
        viewModel = vm
        uiState = JobFormUiStateAppleKt.createEmptyJobFormUiState()
        cancellable = vm.observeUiStateForApple().collect(
            onEach: { [weak self] state in
                DispatchQueue.main.async {
                    self?.uiState = state
                }
            },
            onComplete: {},
            onError: { error in
                print("Flow error: \(error)")
            }
        )
    }

    deinit {
        cancellable?.cancel()
    }
}

struct JobFormView: View {
    let applicationId: String?
    @Environment(\.dismiss) private var dismiss
    @StateObject private var coordinator = JobFormCoordinator()

    var body: some View {
        Form {
            if let err = coordinator.uiState.errorMessage {
                Section {
                    Text(err)
                        .foregroundStyle(.red)
                }
            }

            Section("Información general") {
                TextField("Empresa", text: companyBinding)
                TextField("Pago", text: paymentBinding)
                TextField("Tipo de contrato", text: contractBinding)
                TextField("Duración", text: durationBinding)
                TextField("Reclutador", text: recruiterBinding)
            }

            Section("Staff augmentation") {
                Toggle("Staff augmentation", isOn: staffAugBinding)
            }

            Section("Estado de entrevistas") {
                Toggle("Screening", isOn: screeningBinding)
                Toggle("Técnica", isOn: technicalBinding)
                Toggle("Fit", isOn: fitBinding)
                Toggle("Oferta", isOn: offerBinding)
            }

            Section("Beneficios") {
                TextField("PTO", text: ptoBinding)
                TextField("Vacaciones", text: holidaysBinding)
            }

            Section("Fechas") {
                TextField("Último contacto (YYYY-MM-DD)", text: lastContactBinding)
                TextField("Contacto inicial (YYYY-MM-DD)", text: initialContactBinding)
            }

            Section("Estado") {
                Toggle("Prioridad", isOn: priorityBinding)
                Toggle("Activa", isOn: activeBinding)
            }
        }
        .navigationTitle(title)
        .toolbar {
            ToolbarItem(placement: .confirmationAction) {
                Button("Guardar") {
                    coordinator.viewModel.saveApplication()
                }
                .disabled(coordinator.uiState.isLoading)
            }
        }
        .onAppear {
            coordinator.viewModel.loadApplication(applicationId: applicationId)
        }
        .onChange(of: coordinator.uiState.isSaved) { _, saved in
            if saved { dismiss() }
        }
    }

    private var title: String {
        coordinator.uiState.isEditing ? "Editar aplicación" : "Nueva aplicación"
    }

    private var companyBinding: Binding<String> {
        Binding(
            get: { coordinator.uiState.company },
            set: { v in coordinator.viewModel.updateField { $0.withCompany(value: v) } }
        )
    }

    private var paymentBinding: Binding<String> {
        Binding(
            get: { coordinator.uiState.payment },
            set: { v in coordinator.viewModel.updateField { $0.withPayment(value: v) } }
        )
    }

    private var contractBinding: Binding<String> {
        Binding(
            get: { coordinator.uiState.contractType },
            set: { v in coordinator.viewModel.updateField { $0.withContractType(value: v) } }
        )
    }

    private var durationBinding: Binding<String> {
        Binding(
            get: { coordinator.uiState.duration },
            set: { v in coordinator.viewModel.updateField { $0.withDuration(value: v) } }
        )
    }

    private var recruiterBinding: Binding<String> {
        Binding(
            get: { coordinator.uiState.recruiter },
            set: { v in coordinator.viewModel.updateField { $0.withRecruiter(value: v) } }
        )
    }

    private var staffAugBinding: Binding<Bool> {
        Binding(
            get: { coordinator.uiState.isStaffAugmentation },
            set: { v in coordinator.viewModel.updateField { $0.withStaffAugmentation(value: v) } }
        )
    }

    private var screeningBinding: Binding<Bool> {
        Binding(
            get: { coordinator.uiState.wasScreeningDone },
            set: { v in coordinator.viewModel.updateField { $0.withScreeningDone(value: v) } }
        )
    }

    private var technicalBinding: Binding<Bool> {
        Binding(
            get: { coordinator.uiState.wasTechnicalDone },
            set: { v in coordinator.viewModel.updateField { $0.withTechnicalDone(value: v) } }
        )
    }

    private var fitBinding: Binding<Bool> {
        Binding(
            get: { coordinator.uiState.wasFitDone },
            set: { v in coordinator.viewModel.updateField { $0.withFitDone(value: v) } }
        )
    }

    private var offerBinding: Binding<Bool> {
        Binding(
            get: { coordinator.uiState.isOfferMade },
            set: { v in coordinator.viewModel.updateField { $0.withOfferMade(value: v) } }
        )
    }

    private var ptoBinding: Binding<String> {
        Binding(
            get: { coordinator.uiState.pto },
            set: { v in coordinator.viewModel.updateField { $0.withPto(value: v) } }
        )
    }

    private var holidaysBinding: Binding<String> {
        Binding(
            get: { coordinator.uiState.holidays },
            set: { v in coordinator.viewModel.updateField { $0.withHolidays(value: v) } }
        )
    }

    private var lastContactBinding: Binding<String> {
        Binding(
            get: { coordinator.uiState.lastContactDate },
            set: { v in coordinator.viewModel.updateField { $0.withLastContactDate(value: v) } }
        )
    }

    private var initialContactBinding: Binding<String> {
        Binding(
            get: { coordinator.uiState.initialContactDate },
            set: { v in coordinator.viewModel.updateField { $0.withInitialContactDate(value: v) } }
        )
    }

    private var priorityBinding: Binding<Bool> {
        Binding(
            get: { coordinator.uiState.isPriority },
            set: { v in coordinator.viewModel.updateField { $0.withPriority(value: v) } }
        )
    }

    private var activeBinding: Binding<Bool> {
        Binding(
            get: { coordinator.uiState.isActive },
            set: { v in coordinator.viewModel.updateField { $0.withActive(value: v) } }
        )
    }
}
