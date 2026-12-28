import { LifecycleDemo } from './lifecycle-demo';
describe('LifecycleDemo', () => {
  it('clears its timer and reports on destroy', () => {
    const demo = new LifecycleDemo();
    const messages: string[] = [];
    demo.destroyed.subscribe(m => messages.push(m));
    demo.ngOnInit();
    demo.ngOnDestroy();
    expect(messages.length).toBe(1);
    expect(messages[0]).toContain('timer cleared in ngOnDestroy');
  });
});
