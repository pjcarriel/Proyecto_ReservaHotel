import { ChangeDetectionStrategy, Component, computed, effect, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { filter, map } from 'rxjs';
import { IconComponent } from '../icon/icon';
import { HealthService } from '../../services/health-service';
import { LoginService } from '../../services/login-service';
import { Rol } from '../../models/rol';
import { SECCIONES_MENU } from './menu-opciones';

type EstadoApi = 'verificando' | 'conectada' | 'sin-conexion';

const CLAVE_COLAPSADO = 'hotel.menu-colapsado';

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive, IconComponent],
  selector: 'app-menu-component',
  host: { '(document:keydown.escape)': 'cerrarMenuUsuario()' },
  changeDetection: ChangeDetectionStrategy.OnPush,
  styleUrl: './menu-component.css',
  templateUrl: './menu-component.html',
})
export class MenuComponent {
  private healthService = inject(HealthService);
  private loginService = inject(LoginService);
  private router = inject(Router);

  // Usuario de la sesión (nombre, rol y cerrar sesión)
  readonly usuario = this.loginService.usuarioSession;
  readonly esAdmin = computed(() => this.usuario()?.rol === Rol.ADMIN);
  readonly rolTexto = computed(() => this.esAdmin() ? 'Administrador' : 'Recepcionista');
  // Ícono del perfil según el rol (en lugar de foto)
  readonly rolIcono = computed(() => this.esAdmin() ? 'admin' : 'recepcionista');

  menuUsuarioAbierto = signal(false);

  // Solo las opciones que el rol del usuario puede usar; se ocultan las secciones que quedan vacías
  readonly secciones = computed(() => {
    this.usuario(); // se vuelve a calcular cuando cambia la sesión
    return SECCIONES_MENU
      .map(seccion => ({
        ...seccion,
        opciones: seccion.opciones.filter(op => this.loginService.isRole(op.roles)),
      }))
      .filter(seccion => seccion.opciones.length > 0);
  });

  menuAbierto = signal(false);                       // cajón en celular
  colapsado = signal(MenuComponent.leerColapsado()); // solo íconos en escritorio
  estadoApi = signal<EstadoApi>('verificando');

  readonly fecha = new Intl.DateTimeFormat('es-EC', {
    weekday: 'long', day: 'numeric', month: 'long',
  }).format(new Date());

  private url = toSignal(
    this.router.events.pipe(
      filter(e => e instanceof NavigationEnd),
      map(e => e.urlAfterRedirects),
    ),
    { initialValue: this.router.url },
  );

  // Sección y opción de la pantalla actual, para la ruta de navegación de la barra superior
  actual = computed(() => {
    const ruta = this.url().split(/[?#]/)[0] || '/';
    for (const seccion of this.secciones()) {
      const opcion = seccion.opciones.find(o => o.ruta === ruta);
      if (opcion) return { seccion: seccion.titulo, opcion };
    }
    return null;
  });

  constructor() {
    this.verificarApi();

    // En celular, cerrar el menú al cambiar de pantalla
    this.router.events
      .pipe(filter(e => e instanceof NavigationEnd), takeUntilDestroyed())
      .subscribe(() => {
        this.cerrarMenu();
        this.cerrarMenuUsuario();
      });

    // Recordar si el menú quedó contraído
    effect(() => {
      try {
        localStorage.setItem(CLAVE_COLAPSADO, String(this.colapsado()));
      } catch {
        // sin acceso a localStorage: no pasa nada, solo no se recuerda
      }
    });
  }

  verificarApi(): void {
    this.estadoApi.set('verificando');
    this.healthService.verificar().subscribe({
      next: () => this.estadoApi.set('conectada'),
      error: () => this.estadoApi.set('sin-conexion'),
    });
  }

  alternarMenu(): void {
    this.menuAbierto.update(v => !v);
  }

  alternarColapsado(): void {
    this.colapsado.update(v => !v);
  }

  alternarMenuUsuario(): void {
    this.menuUsuarioAbierto.update(v => !v);
  }

  cerrarMenuUsuario(): void {
    this.menuUsuarioAbierto.set(false);
  }

  cerrarMenu(): void {
    this.menuAbierto.set(false);
  }

  cerrarSesion(): void {
    this.cerrarMenuUsuario();
    this.loginService.logout();
    this.router.navigate(['/login']);
  }

  private static leerColapsado(): boolean {
    try {
      return localStorage.getItem(CLAVE_COLAPSADO) === 'true';
    } catch {
      return false;
    }
  }
}
