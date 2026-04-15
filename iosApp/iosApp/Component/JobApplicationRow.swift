import Shared
import SwiftUI

struct JobApplicationRow: View {
    let application: JobApplication

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            HStack {
                Text(application.company)
                    .font(.headline)
                if application.isPriority {
                    Image(systemName: "star.fill")
                        .foregroundStyle(.yellow)
                }
                Spacer()
                Text(application.isActive ? "Activa" : "Inactiva")
                    .font(.caption)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 4)
                    .background(application.isActive ? Color.green.opacity(0.2) : Color.gray.opacity(0.2))
                    .clipShape(Capsule())
            }
            Text("\(application.payment) · \(application.contractType)")
                .font(.subheadline)
                .foregroundStyle(.secondary)
            HStack(spacing: 8) {
                if application.wasScreeningDone {
                    Label("Screening", systemImage: "checkmark.circle")
                        .font(.caption2)
                }
                if application.wasTechnicalDone {
                    Label("Técnica", systemImage: "checkmark.circle")
                        .font(.caption2)
                }
                if application.wasFitDone {
                    Label("Fit", systemImage: "checkmark.circle")
                        .font(.caption2)
                }
            }
            .foregroundStyle(.secondary)
        }
        .padding(.vertical, 4)
    }
}
