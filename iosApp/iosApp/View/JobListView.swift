import Shared
import SwiftUI

private final class JobListCoordinator: ObservableObject {
    let viewModel: JobListViewModel
    @Published var uiState: JobListUiState
    private var cancellable: Shared.Cancellable?

    init() {
        let helper = ViewModelHelper()
        let vm = helper.getJobListViewModel()
        viewModel = vm
        uiState = JobListUiState.Loading.shared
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

struct JobListView: View {
    @StateObject private var coordinator = JobListCoordinator()
    @State private var path = NavigationPath()

    var body: some View {
        NavigationStack(path: $path) {
            listContent
                .navigationTitle("Job Applications")
                .navigationDestination(for: String.self) { id in
                    JobFormView(applicationId: id == "new" ? nil : id)
                }
                .toolbar {
                    ToolbarItem(placement: .primaryAction) {
                        Button {
                            path.append("new")
                        } label: {
                            Image(systemName: "plus")
                        }
                    }
                }
        }
    }

    @ViewBuilder
    private var listContent: some View {
        let state = coordinator.uiState
        if state is JobListUiState.Loading {
            ProgressView()
                .frame(maxWidth: .infinity, maxHeight: .infinity)
        } else if let err = state as? JobListUiState.Error {
            Text(err.message)
                .foregroundStyle(.red)
                .padding()
        } else if let success = state as? JobListUiState.Success {
            if success.applications.isEmpty {
                Text("No hay aplicaciones. Pulsa + para añadir.")
                    .foregroundStyle(.secondary)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else {
                List {
                    ForEach(success.applications, id: \.id) { app in
                        NavigationLink(value: app.id) {
                            JobApplicationRow(application: app)
                        }
                    }
                    .onDelete { indexSet in
                        let apps = success.applications
                        indexSet.forEach { idx in
                            guard apps.indices.contains(idx) else { return }
                            coordinator.viewModel.deleteApplication(id: apps[idx].id)
                        }
                    }
                }
            }
        } else {
            ProgressView()
        }
    }
}
