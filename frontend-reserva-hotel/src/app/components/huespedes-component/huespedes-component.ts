import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { PageHeaderComponent } from '../../layout/page-header/page-header';
import { IconComponent } from '../../layout/icon/icon';
import { HuespedService } from '../../services/huesped-service';
import { Huesped, HuespedRequest } from '../../models/huesped';

export type TipoDocumento = 'CEDULA' | 'PASAPORTE';

// Valida una cédula ecuatoriana: 10 dígitos, provincia 01-24 (o 30),
// tercer dígito menor a 6 y dígito verificador por módulo 10.
export function esCedulaEcuatoriana(valor: string): boolean {
  if (!/^\d{10}$/.test(valor)) return false;
  const provincia = Number(valor.substring(0, 2));
  if (!((provincia >= 1 && provincia <= 24) || provincia === 30)) return false;
  if (Number(valor[2]) >= 6) return false;

  const coeficientes = [2, 1, 2, 1, 2, 1, 2, 1, 2];
  let suma = 0;
  for (let i = 0; i < 9; i++) {
    let producto = Number(valor[i]) * coeficientes[i];
    if (producto > 9) producto -= 9;
    suma += producto;
  }
  const verificador = (10 - (suma % 10)) % 10;
  return verificador === Number(valor[9]);
}

@Component({
  imports: [ReactiveFormsModule, PageHeaderComponent, IconComponent],
  selector: 'app-huespedes-component',
  changeDetection: ChangeDetectionStrategy.OnPush,
  styleUrl: './huespedes-component.css',
  templateUrl: './huespedes-component.html',
})
export class HuespedesComponent implements OnInit {
  private fb = inject(FormBuilder);
  private huespedService = inject(HuespedService);

  huespedes = signal<Huesped[]>([]);
  cargando = signal<boolean>(true);
  errorCarga = signal<string | null>(null);
  filtro = signal<string>('');
  mensajeExito = signal<string | null>(null);

  // Estado del modal de creación / edición
  modalAbierto = signal<boolean>(false);
  editandoId = signal<number | null>(null);
  cargandoEdicion = signal<number | null>(null);
  errorEdicion = signal<string | null>(null);
  guardando = signal<boolean>(false);
  errorFormulario = signal<string | null>(null);

  // Estado del modal de confirmación para eliminar
  huespedAEliminar = signal<Huesped | null>(null);
  eliminando = signal<boolean>(false);
  errorEliminar = signal<string | null>(null);

  readonly filasEsqueleto = [1, 2, 3, 4, 5];

  huespedesFiltrados = computed(() => {
    const q = this.filtro().trim().toLowerCase();
    const lista = this.huespedes();
    if (!q) return lista;
    return lista.filter(h =>
      h.cedula.toLowerCase().includes(q) ||
      h.nombres.toLowerCase().includes(q) ||
      h.apellidos.toLowerCase().includes(q) ||
      h.email.toLowerCase().includes(q) ||
      (h.telefono ?? '').toLowerCase().includes(q)
    );
  });

  tipoDocumento = signal<TipoDocumento>('CEDULA');

  // Valida según el tipo de documento seleccionado en el switch
  private validarDocumento = (control: AbstractControl<string>): ValidationErrors | null => {
    const valor = (control.value ?? '').trim();
    if (!valor) return null;
    if (this.tipoDocumento() === 'CEDULA') {
      if (!/^\d{10}$/.test(valor)) return { cedulaFormato: true };
      if (!esCedulaEcuatoriana(valor)) return { cedulaInvalida: true };
      return null;
    }
    return /^[A-Za-z0-9]{5,13}$/.test(valor) ? null : { pasaporteFormato: true };
  };

  frmHuesped = this.fb.nonNullable.group({
    cedula: ['', [Validators.required, this.validarDocumento]],
    nombres: ['', [Validators.required, Validators.maxLength(60)]],
    apellidos: ['', [Validators.required, Validators.maxLength(60)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(100)]],
    telefono: ['', [Validators.maxLength(20)]],
  });

  ngOnInit(): void {
    this.cargarHuespedes();
  }

  cargarHuespedes(): void {
    this.cargando.set(true);
    this.errorCarga.set(null);

    this.huespedService.listar().subscribe({
      next: lista => {
        this.huespedes.set(lista);
        this.cargando.set(false);
      },
      error: (err: Error) => {
        this.errorCarga.set(err.message);
        this.cargando.set(false);
      },
    });
  }

  abrirNuevo(): void {
    this.editandoId.set(null);
    this.errorFormulario.set(null);
    this.tipoDocumento.set('CEDULA');
    this.frmHuesped.reset({
      cedula: '',
      nombres: '',
      apellidos: '',
      email: '',
      telefono: '',
    });
    this.modalAbierto.set(true);
  }

  // Consulta el huésped actualizado (GET /huesped/{id}) antes de abrir el formulario
  abrirEditar(huesped: Huesped): void {
    if (this.cargandoEdicion() !== null) return;
    this.cargandoEdicion.set(huesped.id);
    this.errorEdicion.set(null);

    this.huespedService.buscarPorId(huesped.id).subscribe({
      next: actual => {
        this.cargandoEdicion.set(null);
        this.editandoId.set(actual.id);
        this.errorFormulario.set(null);
        this.tipoDocumento.set(/^\d{10}$/.test(actual.cedula) ? 'CEDULA' : 'PASAPORTE');
        this.frmHuesped.reset({
          cedula: actual.cedula,
          nombres: actual.nombres,
          apellidos: actual.apellidos,
          email: actual.email,
          telefono: actual.telefono ?? '',
        });
        this.modalAbierto.set(true);
      },
      error: (err: Error) => {
        this.cargandoEdicion.set(null);
        this.errorEdicion.set(err.message);
      },
    });
  }

  cambiarTipoDocumento(tipo: TipoDocumento): void {
    if (this.tipoDocumento() === tipo) return;
    this.tipoDocumento.set(tipo);
    const control = this.frmHuesped.controls.cedula;
    control.setValue('');
    control.markAsUntouched();
  }

  // Filtra lo que se escribe: solo dígitos en cédula, solo letras y números en pasaporte
  filtrarDocumento(evento: Event): void {
    const input = evento.target as HTMLInputElement;
    const limpio = this.tipoDocumento() === 'CEDULA'
      ? input.value.replace(/\D/g, '').slice(0, 10)
      : input.value.replace(/[^A-Za-z0-9]/g, '').toUpperCase().slice(0, 13);
    if (limpio !== input.value) {
      input.value = limpio;
    }
    this.frmHuesped.controls.cedula.setValue(limpio);
  }

  cerrarModal(): void {
    if (this.guardando()) return;
    this.modalAbierto.set(false);
    this.editandoId.set(null);
    this.errorFormulario.set(null);
  }

  guardar(): void {
    if (this.frmHuesped.invalid) {
      this.frmHuesped.markAllAsTouched();
      return;
    }

    this.guardando.set(true);
    this.errorFormulario.set(null);

    const raw = this.frmHuesped.getRawValue();
    const payload: HuespedRequest = {
      cedula: raw.cedula.trim().toUpperCase(),
      nombres: raw.nombres.trim(),
      apellidos: raw.apellidos.trim(),
      email: raw.email.trim(),
      telefono: raw.telefono.trim() ? raw.telefono.trim() : null,
    };

    const id = this.editandoId();
    const peticion$ = id === null
      ? this.huespedService.crear(payload)
      : this.huespedService.actualizar(id, payload);

    peticion$.subscribe({
      next: res => {
        if (id === null) {
          this.huespedes.update(lista => [...lista, res.result]);
        } else {
          this.huespedes.update(lista =>
            lista.map(item => (item.id === id ? res.result : item))
          );
        }
        this.guardando.set(false);
        this.modalAbierto.set(false);
        this.editandoId.set(null);
        this.mostrarExito(res.message);
      },
      error: (err: Error) => {
        this.errorFormulario.set(err.message);
        this.guardando.set(false);
      },
    });
  }

  confirmarEliminar(huesped: Huesped): void {
    this.errorEliminar.set(null);
    this.huespedAEliminar.set(huesped);
  }

  cancelarEliminar(): void {
    if (this.eliminando()) return;
    this.huespedAEliminar.set(null);
    this.errorEliminar.set(null);
  }

  ejecutarEliminar(): void {
    const objetivo = this.huespedAEliminar();
    if (!objetivo) return;

    this.eliminando.set(true);
    this.errorEliminar.set(null);

    this.huespedService.eliminar(objetivo.id).subscribe({
      next: res => {
        this.huespedes.update(lista => lista.filter(h => h.id !== objetivo.id));
        this.eliminando.set(false);
        this.huespedAEliminar.set(null);
        this.mostrarExito(res.message);
      },
      error: (err: Error) => {
        this.errorEliminar.set(err.message);
        this.eliminando.set(false);
      },
    });
  }

  private mostrarExito(mensaje: string): void {
    this.mensajeExito.set(mensaje);
    setTimeout(() => {
      if (this.mensajeExito() === mensaje) {
        this.mensajeExito.set(null);
      }
    }, 4000);
  }
}